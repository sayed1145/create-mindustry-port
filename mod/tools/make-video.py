#!/usr/bin/env python3
"""把 test/film.sh 录下的游戏帧合成宣传片（中文字幕 + 原创合成配乐）。
用法：python3 tools/make-video.py 帧目录 输出.mp4   （需要 ffmpeg 与 Noto Sans CJK 字体）"""
import math, struct, subprocess, sys, tempfile, wave, os

frames, out = sys.argv[1], sys.argv[2]
FPS, END = 30, 4.0
n = len([f for f in os.listdir(frames) if f.endswith('.png')])
game = n / FPS
total = game + END
tmp = tempfile.mkdtemp()

def ts(t):
    return f"{int(t//3600)}:{int(t%3600//60):02d}:{t%60:05.2f}"

# 镜头起点（帧）与字幕
caps = [
    (150, 360, "旋转就是动力", "水车 · 齿轮 · 大齿轮变速 · 齿轮箱 · 传动杆 · 应力表"),
    (360, 660, "矿物翻倍生产线", "钻头 → 粉碎轮 → 鼓风机清洗 → 压力机压板"),
    (660, 870, "混合与装配", "搅拌器 · 序列装配台 · 石磨 · 机械臂"),
    (870, 1020, "接入像素工厂电网", "风车 → 交流发电机 → 电池 / 电动马达"),
    (1020, 1120, "应力过载！", "消耗超过容量，整个网络停机"),
    (1120, 1230, "加一台水车", "应力容量提升，机器恢复运转"),
    (1230, 1470, "土豆加农炮", "收割机种土豆，炮塔发射土豆"),
    (1470, 1620, "全中文内容", "方块 · 物品 · 说明 · 战役科技树节点"),
    (1620, n, "游戏内百科", "机器配方\\N一目了然"),
]
head = """[Script Info]
ScriptType: v4.00+
PlayResX: 1280
PlayResY: 720

[V4+ Styles]
Format: Name, Fontname, Fontsize, PrimaryColour, SecondaryColour, OutlineColour, BackColour, Bold, Italic, Underline, StrikeOut, ScaleX, ScaleY, Spacing, Angle, BorderStyle, Outline, Shadow, Alignment, MarginL, MarginR, MarginV, Encoding
Style: H,Noto Sans CJK SC,42,&H0052C8FF,&H0,&H00101014,&H90000000,1,0,0,0,100,100,1,0,1,4,1,2,40,40,84,1
Style: S,Noto Sans CJK SC,26,&H00FFFFFF,&H0,&H00101014,&H90000000,0,0,0,0,100,100,0,0,1,3,1,2,40,40,42,1
Style: T,Noto Sans CJK SC,96,&H0052C8FF,&H0,&H00101014,&H90000000,1,0,0,0,100,100,6,0,1,6,3,5,40,40,40,1
Style: U,Noto Sans CJK SC,32,&H00FFFFFF,&H0,&H00101014,&H90000000,0,0,0,0,100,100,2,0,1,4,1,5,40,40,40,1

[Events]
Format: Layer, Start, End, Style, Name, MarginL, MarginR, MarginV, Effect, Text
"""
ev = []
def line(a, b, style, text, extra=""):
    ev.append(f"Dialogue: 0,{ts(a)},{ts(b)},{style},,0,0,0,,{{\\fad(250,200){extra}}}{text}")

line(0.2, 4.9, "T", "机械动力", "\\pos(640,470)")
line(0.5, 4.9, "U", "Create 玩法移植 · Mindustry v160.5 模组（非官方）", "\\pos(640,560)")
line(0.8, 4.9, "U", "桌面端与安卓端同一个 jar", "\\pos(640,610)")
for a, b, h, s in caps:
    # 百科与建造菜单镜头把字幕移到顶部左侧，避免挡住界面
    pos_h, pos_s = ("\\an4\\pos(24,300)", "\\an4\\pos(24,345)") if a >= 1470 else ("", "")
    line(a / FPS + 0.1, b / FPS - 0.05, "H", h, pos_h)
    line(a / FPS + 0.2, b / FPS - 0.05, "S", s if a < 1470 else s.replace(" · ", "·"), pos_s)
line(game + 0.3, total, "T", "机械动力", "\\pos(640,270)")
line(game + 0.6, total, "U", "把 create-mindustry.jar 放进模组文件夹即可游玩", "\\pos(640,400)")
line(game + 0.9, total, "U", "画面均为 v160.5 客户端实机录制（演示场景）· 贴图原创", "\\pos(640,460)")
ass = os.path.join(tmp, 'c.ass')
open(ass, 'w', encoding='utf-8').write(head + "\n".join(ev) + "\n")

# 配乐：简单的拨弦琶音 + 低音，纯代码合成
RATE = 44100
buf = [0.0] * int(total * RATE)
def note(t, midi, dur, vol):
    f = 440 * 2 ** ((midi - 69) / 12)
    s0 = int(t * RATE)
    for i in range(int(dur * RATE)):
        if s0 + i >= len(buf): break
        x = i / RATE
        env = min(1, x / 0.008) * math.exp(-x * 4.5 / dur)
        buf[s0 + i] += vol * env * (math.sin(2*math.pi*f*x) + 0.3*math.sin(4*math.pi*f*x) + 0.12*math.sin(6*math.pi*f*x))
beat = 60 / 108 / 2
chords = [(48, 60, 64, 67, 71), (45, 57, 60, 64, 69), (41, 57, 60, 65, 69), (43, 55, 59, 62, 67)]
pattern = [0, 1, 2, 3, 2, 1, 2, 1]
k = 0
while k * beat < total - 0.5:
    c = chords[(k // 8) % 4]
    note(k * beat, c[1 + pattern[k % 8]] + 12, 0.45, 0.10)
    if k % 4 == 0: note(k * beat, c[0], 1.0, 0.20)
    if k % 2 == 1: note(k * beat, 96, 0.04, 0.025)
    k += 1
wav = os.path.join(tmp, 'm.wav')
with wave.open(wav, 'wb') as w:
    w.setnchannels(1); w.setsampwidth(2); w.setframerate(RATE)
    fade = lambda i: min(1, i / RATE, (len(buf) - i) / (2 * RATE))
    w.writeframes(b''.join(struct.pack('<h', int(max(-1, min(1, v * fade(i))) * 32000)) for i, v in enumerate(buf)))

vf = (f"[0:v]tpad=stop_mode=clone:stop_duration={END},"
      f"drawbox=x=0:y=0:w=iw:h=ih:color=black@0.82:t=fill:enable='gte(t,{game})',"
      f"subtitles={ass},fade=in:st=0:d=0.5,fade=out:st={total-0.6}:d=0.6,format=yuv420p[v]")
subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-framerate', str(FPS), '-pattern_type', 'glob',
    '-i', os.path.join(frames, 'f*.png'), '-i', wav, '-filter_complex', vf, '-map', '[v]', '-map', '1:a',
    '-c:v', 'libx264', '-preset', 'slow', '-crf', '24', '-c:a', 'aac', '-b:a', '128k', '-shortest',
    '-movflags', '+faststart', out], check=True)
print(f"{out}: {total:.1f}s")
