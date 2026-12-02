#!/usr/bin/env python3
"""Mock REST API server sederhana untuk LaporKampus (GET /laporan, GET /laporan/{id}, POST /laporan, PUT /laporan/{id})."""

from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import json
import threading

DATA_LOCK = threading.Lock()


def initial_reports():
    return [
        {
            "id": 1,
            "judul": "Proyektor mati",
            "lokasi": "GKU 1 R201",
            "status": "Baru",
            "dibuatPada": "2026-10-05",
        },
        {
            "id": 2,
            "judul": "AC mati",
            "lokasi": "GKU 2 R102",
            "status": "Diproses",
            "petugas": "Pak Joko",
            "dibuatPada": "2026-10-05",
        },
        {
            "id": 3,
            "judul": "Keran bocor",
            "lokasi": "Gedung C L1",
            "status": "Selesai",
            "catatan": "Diganti",
            "dibuatPada": "2026-10-05",
        },
    ]


REPORTS = initial_reports()


class LaporKampusHandler(BaseHTTPRequestHandler):
    def _send_json(self, code: int, payload):
        body = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        self.send_response(code)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def _read_json(self):
        length = int(self.headers.get("Content-Length", "0"))
        raw = self.rfile.read(length) if length > 0 else b"{}"
        return json.loads(raw.decode("utf-8"))

    def do_GET(self):
        path = self.path.split("?")[0].rstrip("/") or "/"
        with DATA_LOCK:
            if path == "/laporan":
                self._send_json(200, REPORTS)
                return
            if path.startswith("/laporan/"):
                tail = path.removeprefix("/laporan/")
                if tail.isdigit():
                    target_id = int(tail)
                    found = next((r for r in REPORTS if r["id"] == target_id), None)
                    if found is not None:
                        self._send_json(200, found)
                        return
                self._send_json(404, {"error": "Laporan tidak ditemukan"})
                return
        self._send_json(404, {"error": "Endpoint tidak ditemukan"})

    def do_POST(self):
        path = self.path.split("?")[0].rstrip("/") or "/"
        with DATA_LOCK:
            if path == "/reset":
                REPORTS[:] = initial_reports()
                self._send_json(200, {"ok": True, "count": len(REPORTS)})
                return
            if path == "/laporan":
                data = self._read_json()
                next_id = max((r["id"] for r in REPORTS), default=0) + 1
                item = {
                    "id": next_id,
                    "judul": str(data.get("judul", "")).strip(),
                    "lokasi": str(data.get("lokasi", "")).strip(),
                    "status": "Baru",
                    "dibuatPada": "2026-12-02",
                }
                REPORTS.append(item)
                self._send_json(201, item)
                return
        self._send_json(404, {"error": "Endpoint tidak ditemukan"})

    def do_PUT(self):
        path = self.path.split("?")[0].rstrip("/") or "/"
        if path.startswith("/laporan/"):
            tail = path.removeprefix("/laporan/")
            if tail.isdigit():
                target_id = int(tail)
                data = self._read_json()
                with DATA_LOCK:
                    found = next((r for r in REPORTS if r["id"] == target_id), None)
                    if found is None:
                        self._send_json(404, {"error": "Laporan tidak ditemukan"})
                        return
                    for key in ("judul", "lokasi", "status", "petugas", "catatan"):
                        if key in data:
                            if data[key] is None:
                                found.pop(key, None)
                            else:
                                found[key] = data[key]
                    self._send_json(200, found)
                    return
        self._send_json(404, {"error": "Endpoint tidak ditemukan"})


if __name__ == "__main__":
    server = ThreadingHTTPServer(("0.0.0.0", 18080), LaporKampusHandler)
    print("Mock API LaporKampus berjalan di http://0.0.0.0:18080")
    server.serve_forever()
