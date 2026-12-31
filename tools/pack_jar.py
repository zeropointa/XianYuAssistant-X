import os
import sys
from build import compile_all, pack_jar, sync_resources

# 兼容旧入口：统一改为单源编译 + 无冲突资源覆盖
def main():
    base_name = sys.argv[1] if len(sys.argv) > 1 else "app-400-r23.jar"
    out_name = sys.argv[2] if len(sys.argv) > 2 else "app-400-r24.jar"
    res_root = sync_resources()
    class_root = compile_all()
    pack_jar(base_name, out_name, class_root, res_root)


if __name__ == "__main__":
    main()
