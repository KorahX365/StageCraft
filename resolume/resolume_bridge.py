"""
TmrwCraft -> Resolume Arena Real-Time HD Bridge (600x200 JPEG over UDP 6455)
Captures Resolume Arena's output window (or Spout / custom screen region) and streams
directly to Minecraft's LED Video Wall + 4x2 Barricade Banner.
"""
import argparse
import ctypes
from ctypes import wintypes
import io
import socket
import sys
import time
from PIL import Image, ImageGrab

VIDEO_PORT = 6455


def find_window_rect(substring):
    user32 = ctypes.windll.user32
    found = []

    @ctypes.WINFUNCTYPE(wintypes.BOOL, wintypes.HWND, wintypes.LPARAM)
    def enum_cb(hwnd, lparam):
        if not user32.IsWindowVisible(hwnd):
            return True
        length = user32.GetWindowTextLengthW(hwnd)
        if length <= 0:
            return True
        buf = ctypes.create_unicode_buffer(length + 1)
        user32.GetWindowTextW(hwnd, buf, length + 1)
        title = buf.value
        if substring.lower() in title.lower():
            rect = wintypes.RECT()
            if user32.GetWindowRect(hwnd, ctypes.byref(rect)):
                w = rect.right - rect.left
                h = rect.bottom - rect.top
                if w >= 100 and h >= 60:
                    found.append((title, (rect.left, rect.top, rect.right, rect.bottom)))
        return True

    user32.EnumWindows(enum_cb, 0)
    return found[0] if found else None


def encode_frame(img, quality=85):
    if img.mode != "RGB":
        img = img.convert("RGB")
    resized = img.resize((600, 200), Image.Resampling.BILINEAR)
    buf = io.BytesIO()
    resized.save(buf, format="JPEG", quality=quality)
    return buf.getvalue()


def main():
    ap = argparse.ArgumentParser(description="Stream Resolume Arena output to TmrwCraft Minecraft LED Wall")
    ap.add_argument("--host", default="127.0.0.1", help="Target Minecraft server/client IP (default 127.0.0.1)")
    ap.add_argument("--port", type=int, default=VIDEO_PORT, help="UDP video port (default 6455)")
    ap.add_argument("--fps", type=int, default=25, help="Target FPS (default 25)")
    ap.add_argument("--window", default="Arena", help="Window title substring to capture (default 'Arena')")
    ap.add_argument("--spout", default="", help="Optional Spout2 sender name (if SpoutGL is installed)")
    ap.add_argument("--rect", default="", help="Optional fixed screen bbox x1,y1,x2,y2")
    ap.add_argument("--quality", type=int, default=84, help="JPEG quality 50..95 (default 84)")
    args = ap.parse_args()

    sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    spout_rx = None
    if args.spout:
        try:
            import SpoutGL
            spout_rx = SpoutGL.SpoutReceiver()
            spout_rx.setReceiverName(args.spout)
            print(f"[Resolume Bridge] Spout2 nativo activo: '{args.spout}'")
        except Exception as ex:
            print(f"[Resolume Bridge] Spout2 no disponible ({ex}); usando captura de ventana.")
            spout_rx = None

    fixed_bbox = None
    if args.rect:
        parts = [int(x.strip()) for x in args.rect.split(",")]
        if len(parts) == 4:
            fixed_bbox = tuple(parts)

    print(f"[Resolume Bridge] Streaming 600x200 JPEG -> {args.host}:{args.port} @ {args.fps} FPS")
    print(f"[Resolume Bridge] Buscando ventana '{args.window}' (Ctrl+C para parar)...")

    interval = 1.0 / max(1, min(60, args.fps))
    last_title = None
    try:
        while True:
            t0 = time.perf_counter()
            img = None
            if spout_rx is not None:
                try:
                    if spout_rx.receiveImage(None, 0, False, 0) and spout_rx.getSenderWidth() > 0:
                        w, h = spout_rx.getSenderWidth(), spout_rx.getSenderHeight()
                        buf = bytearray(w * h * 4)
                        if spout_rx.receiveImage(buf, 0x1908, False, 0):  # GL_RGBA
                            img = Image.frombytes("RGBA", (w, h), bytes(buf))
                except Exception:
                    img = None
            if img is None:
                bbox = fixed_bbox
                if bbox is None:
                    win = find_window_rect(args.window)
                    if win:
                        title, bbox = win
                        if title != last_title:
                            print(f"[Resolume Bridge] Capturando ventana: {title} {bbox}")
                            last_title = title
                    else:
                        if last_title != "__SCREEN__":
                            print("[Resolume Bridge] Ventana no encontrada; capturando pantalla principal.")
                            last_title = "__SCREEN__"
                        bbox = None
                img = ImageGrab.grab(bbox=bbox, all_screens=True)
            jpg = encode_frame(img, quality=args.quality)
            pkt = b"TMRWJPG\x01" + jpg
            if len(pkt) <= 65400:
                sock.sendto(pkt, (args.host, args.port))
            else:
                jpg = encode_frame(img, quality=max(45, args.quality - 20))
                pkt = b"TMRWJPG\x01" + jpg
                if len(pkt) <= 65400:
                    sock.sendto(pkt, (args.host, args.port))

            dt = time.perf_counter() - t0
            if dt < interval:
                time.sleep(interval - dt)
    except KeyboardInterrupt:
        sock.sendto(b"TMRWJPG\x00", (args.host, args.port))
        print("\n[Resolume Bridge] Detenido. Pantalla devuelta a modo DMX.")


if __name__ == "__main__":
    main()
