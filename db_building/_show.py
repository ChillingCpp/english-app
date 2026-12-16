import io
import sys

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8', errors='backslashreplace')

# usage: py _show.py <path> [start] [end]
p = sys.argv[1]
start = int(sys.argv[2]) if len(sys.argv) > 2 else 1
end = int(sys.argv[3]) if len(sys.argv) > 3 else 10 ** 9
lines = open(p, encoding='utf-8').read().splitlines()
for i, l in enumerate(lines[start - 1:end], start):
    print(f'{i}: {l}')
