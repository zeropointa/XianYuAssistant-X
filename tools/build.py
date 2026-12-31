import os
import shutil
import subprocess
import sys
import time
import zipfile
import re

W = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
JAVAC = os.environ.get("JAVAC") or shutil.which("javac") or "javac"

PATCH_SOURCES = [
    "com/feijimiao/xianyuassistant/config/WebMvcConfig.java",
    "com/feijimiao/xianyuassistant/controller/DashboardController.java",
    "com/feijimiao/xianyuassistant/controller/DataPanelController.java",
    "com/feijimiao/xianyuassistant/controller/OrderController.java",
    "com/feijimiao/xianyuassistant/controller/RelistController.java",
    "com/feijimiao/xianyuassistant/controller/SystemController.java",
    "com/feijimiao/xianyuassistant/controller/dto/ItemListFromDbReqDTO.java",
    "com/feijimiao/xianyuassistant/event/chatMessageEvent/lister/ChatMessageEventAutoRateListener.java",
    "com/feijimiao/xianyuassistant/event/chatMessageEvent/lister/ChatMessageEventDeliveryPushFlushListener.java",
    "com/feijimiao/xianyuassistant/mapper/XianyuGoodsAutoDeliveryConfigMapper.java",
    "com/feijimiao/xianyuassistant/mapper/XianyuGoodsOrderMapper.java",
    "com/feijimiao/xianyuassistant/mapper/XianyuOperationLogMapper.java",
    "com/feijimiao/xianyuassistant/service/DeliveryChatPusher.java",
    "com/feijimiao/xianyuassistant/service/DeliveryTailService.java",
    "com/feijimiao/xianyuassistant/service/GoodsInfoService.java",
    "com/feijimiao/xianyuassistant/service/ItemRelistService.java",
    "com/feijimiao/xianyuassistant/service/RemindReceiptService.java",
    "com/feijimiao/xianyuassistant/service/TradeSyncService.java",
    "com/feijimiao/xianyuassistant/service/impl/AutoDeliveryServiceImpl.java",
    "com/feijimiao/xianyuassistant/service/impl/CookieRefreshServiceImpl.java",
    "com/feijimiao/xianyuassistant/service/impl/GoodsInfoServiceImpl.java",
    "com/feijimiao/xianyuassistant/service/impl/ItemServiceImpl.java",
    "com/feijimiao/xianyuassistant/service/impl/OrderReconciliationServiceImpl.java",
    "com/feijimiao/xianyuassistant/service/impl/OrderServiceImpl.java",
    "com/feijimiao/xianyuassistant/service/impl/WebSocketServiceImpl.java",
    "com/feijimiao/xianyuassistant/utils/XianyuApiCallUtils.java",
    "com/feijimiao/xianyuassistant/utils/XianyuApiUtils.java",
]

RESOURCE_FILES = [
    "application.yaml",
    "logback-spring.xml",
    "static/index.html",
    "static/assets/index-D22WFcfQ.js",
    "static/assets/index-CXPnRZha.js",
    "static/assets/index-CSmRZVnO.js",
    "static/assets/index-h-Hr2tUs.js",
    "static/assets/index-DALVM6dr.js",
    "static/assets/ConnectionDetail-BEWANu7W.js",
    "static/assets/ConnectionDetail-DsriXCX-.js",
    "static/assets/qq-group.jpg",
    "static/assets/xianyu-extra.js",
]

# 清理历史遗留的坏类与原版二维码资源
REMOVE_ENTRIES = {
    "BOOT-INF/classes/com/feijimiao/xianyuassistant/event/chatMessageEvent/lister/ChatMessageEventBargainFreeShipListener.class",
    "BOOT-INF/classes/static/fjm/wx.png",
    "BOOT-INF/classes/static/fjm/",
}


def sync_resources():
    res_root = os.path.join(W, "resources400w")
    c400w = os.path.join(W, "resources")
    if os.path.isdir(res_root):
        shutil.rmtree(res_root)
    for rel in RESOURCE_FILES:
        src = os.path.join(c400w, rel.replace("/", os.sep))
        dst = os.path.join(res_root, rel.replace("/", os.sep))
        if not os.path.exists(src):
            raise FileNotFoundError("Missing resource: " + src)
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        shutil.copy2(src, dst)
    print(f"[build] synced {len(RESOURCE_FILES)} resources -> resources400w")
    return res_root


def compile_all():
    out_dir = os.path.join(W, "build", "patch_unified")
    if os.path.isdir(out_dir):
        shutil.rmtree(out_dir)
    os.makedirs(out_dir, exist_ok=True)

    src_root = os.path.join(W, "src")
    sources = [os.path.join(src_root, s.replace("/", os.sep)) for s in PATCH_SOURCES]
    for s in sources:
        if not os.path.exists(s):
            raise FileNotFoundError("Missing source: " + s)

    cp = ";".join([
        os.path.join(W, "upstream", "c400"),
        os.path.join(W, "upstream", "lib400", "*"),
        os.path.join(W, "libs", "lombok-1.18.38.jar"),
    ])
    cmd = [JAVAC, "--release", "21", "-parameters", "-encoding", "UTF-8", "-nowarn", "-cp", cp, "-d", out_dir] + sources
    print(f"[build] compiling {len(sources)} java files -> build/patch_unified ...")
    proc = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace")
    if proc.stdout.strip():
        print(proc.stdout.strip())
    if proc.stderr.strip():
        print(proc.stderr.strip())
    if proc.returncode != 0:
        raise SystemExit(f"[build] javac failed with code {proc.returncode}")
    count = sum(len(fs) for _, _, fs in os.walk(out_dir))
    print(f"[build] compiled OK: {count} class files")
    return out_dir


def pack_jar(base_name, out_name, class_root, res_root):
    base = os.path.join(W, "build", base_name)
    out = os.path.join(W, "build", out_name)
    if os.path.abspath(base) == os.path.abspath(out):
        raise ValueError("base and out must differ")

    overlay = {}
    for root_dir in [class_root, res_root]:
        for dp, _, fn in os.walk(root_dir):
            for f in fn:
                full = os.path.join(dp, f)
                rel = os.path.relpath(full, root_dir).replace("\\", "/")
                key = "BOOT-INF/classes/" + rel
                if key in overlay:
                    raise RuntimeError(f"Overlay collision on {key}: {overlay[key]} vs {full}")
                overlay[key] = full

    print(f"[pack] overlaying {len(overlay)} clean entries onto {base_name} -> {out_name}")
    with zipfile.ZipFile(base) as zi, zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED, allowZip64=True) as zo:
        written = set()
        for info in zi.infolist():
            n = info.filename
            if n in REMOVE_ENTRIES:
                print("[pack] removed obsolete entry:", n)
                continue
            ni = zipfile.ZipInfo(n, info.date_time)
            ni.compress_type = info.compress_type
            ni.external_attr = info.external_attr
            ni.internal_attr = info.internal_attr
            ni.create_system = info.create_system
            data = open(overlay[n], "rb").read() if n in overlay else zi.read(n)
            zo.writestr(ni, data)
            written.add(n)
        for n, full in sorted(overlay.items()):
            if n in written:
                continue
            ni = zipfile.ZipInfo(n, time.localtime(os.stat(full).st_mtime)[:6])
            ni.compress_type = zipfile.ZIP_DEFLATED
            ni.external_attr = 0o644 << 16
            zo.writestr(ni, open(full, "rb").read())

    with zipfile.ZipFile(out) as z:
        bad = z.testzip()
        libs = [i for i in z.infolist() if i.filename.startswith("BOOT-INF/lib/") and i.filename.endswith(".jar")]
        stored = len([i for i in libs if i.compress_type == zipfile.ZIP_STORED])
        print(f"[pack] out={os.path.getsize(out)} bytes, entries={len(z.namelist())}, testzip={bad}, stored_libs={stored}/{len(libs)}")
        if bad is not None:
            raise RuntimeError("Zip integrity check failed: " + str(bad))
        idx = z.read("BOOT-INF/classes/static/index.html").decode("utf-8", "ignore")
        js = z.read("BOOT-INF/classes/static/assets/xianyu-extra.js").decode("utf-8", "ignore")
        m = re.search(r"xianyu-extra\.js\?v=([A-Za-z0-9]+)", idx)
        print("[pack] js_version:", m.group(1) if m else "?",
              "has_batchAsync:", "batchAsync" in js,
              "has_hasMore:", "d.hasMore" in js,
              "has_updateTradeState:", b"updateTradeState" in z.read("BOOT-INF/classes/com/feijimiao/xianyuassistant/mapper/XianyuGoodsOrderMapper.class"))


def prune_old_jars(keep=3):
    bld = os.path.join(W, "build")
    jars = [
        os.path.join(bld, f)
        for f in os.listdir(bld)
        if f.startswith("app-") and f.endswith(".jar")
    ]
    jars.sort(key=lambda p: os.path.getmtime(p), reverse=True)
    for old in jars[keep:]:
        try:
            os.remove(old)
            print(f"[prune] removed old build jar: {os.path.basename(old)}")
        except OSError as e:
            print(f"[prune] skip {os.path.basename(old)}: {e}")


def main():
    base_name = sys.argv[1] if len(sys.argv) > 1 else "app-400-r23.jar"
    out_name = sys.argv[2] if len(sys.argv) > 2 else "app-400-r24.jar"
    res_root = sync_resources()
    class_root = compile_all()
    pack_jar(base_name, out_name, class_root, res_root)
    prune_old_jars(keep=3)


if __name__ == "__main__":
    main()
