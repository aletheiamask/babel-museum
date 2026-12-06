# พิพิธภัณฑ์บาเบล · Babel Museum

นิทรรศการใน Minecraft ที่พาผู้เล่นทำความเข้าใจเรื่องสั้น **"ห้องสมุดแห่งบาเบล"** ของบอร์เฆส (Jorge Luis Borges, 1941) ด้วยการลงมือเล่นทีละห้อง ห้องสมุดในเรื่องนี้มีหนังสือทุกเล่มที่เป็นไปได้ และเกือบทุกเล่มอ่านไม่ออก

ผู้เล่นเริ่มจากกระดาน 2×2 ที่มีแค่ 16 แบบ ไล่ขึ้นไปจนถึงห้องสมุดหกเหลี่ยมที่เขียนด้วยอักษรไทย และค้นหาข้อความของตัวเองได้จริง เดินจบแล้วควรเข้าใจประโยคนี้

> ในห้องสมุดที่มีทุกอย่าง การหาสิ่งที่มีความหมายให้เจอ ยากพอ ๆ กับการเขียนมันขึ้นมาเอง

เป็นปลั๊กอินสำหรับเซิร์ฟเวอร์ Paper ผู้เล่นใช้ Minecraft Java ธรรมดาเข้าเล่นได้เลยโดยไม่ต้องลงม็อด เหมาะกับครูที่อยากใช้สอนคณิตศาสตร์เรื่องการนับและความน่าจะเป็น หรือใครก็ตามที่ชอบเรื่องสั้นเรื่องนี้

[English below](#english)

![ห้องโถงพิพิธภัณฑ์บาเบล](docs/images/lobby.jpg)

## ห้องในพิพิธภัณฑ์

| ห้อง | ได้เล่นอะไร | ได้เข้าใจอะไร |
|---|---|---|
| 1 ครบทุกแบบ | วางลวดลาย 2×2 ของตัวเอง แล้วหาให้เจอบนผนังที่มีครบ 16 แบบ | ทุกแบบมีอยู่แล้ว และชี้ไปที่แบบหนึ่งได้ด้วยคำถามเท่าจำนวนช่อง |
| 2 เริ่มเกินมือ | แข่งหาลวดลาย 3×3 จาก 512 แบบบนพื้นห้อง แล้วนั่งรถรางผ่านทางเดินที่มีลวดลาย 4×4 ครบ 65,536 แบบ | จำนวนแบบเพิ่มเร็วมาก และจะไปถึงแบบที่ต้องการได้ทันที ก็ต่อเมื่อรู้คำตอบครบอยู่แล้ว |
| 3 หอภาพ | วาดภาพขนแกะ 16×16 สิบหกสี แล้วรับ "ใบที่อยู่" ของภาพนั้น | ที่อยู่ของภาพยาวเท่าตัวภาพเอง |
| 4 ห้องสมุดแห่งบาเบล | เดินในห้องหกเหลี่ยมที่มีหนังสืออักษรไทยทุกเล่ม หยิบมาอ่าน และพิมพ์ `/ค้นหา` หาข้อความของตัวเอง | การค้นหาในบาเบลก็คือการเขียนหนังสือเล่มนั้นขึ้นมาทั้งเล่ม |
| 5 บทส่งท้าย | ประตู "เขียนเอง" กับ "ค้นหาในบาเบล" ที่พาไปห้องเดียวกัน | อินเทอร์เน็ต AI และรหัสผ่าน เมื่อมองผ่านบาเบล |

| ห้อง 1: ผนังที่มีลวดลาย 2×2 ครบ 16 แบบ | ห้อง 2: พื้นห้องที่มีลวดลาย 3×3 ครบ 512 แบบ |
|---|---|
| ![ห้อง 1](docs/images/room1.jpg) | ![ห้อง 2](docs/images/room2.jpg) |
| **ห้อง 4: ห้องหกเหลี่ยมในห้องสมุด** | **สมุดพก** |
| ![ห้องสมุด](docs/images/library.jpg) | ![สมุดพก](docs/images/notebook.jpg) |

ทุกห้องมี "เกมทายใจ" ที่ให้ถามได้แค่คำถามแบบใช่หรือไม่ใช่ จำนวนคำถามที่ต้องใช้คือความยาวของที่อยู่ ห้องยิ่งใหญ่ คำถามยิ่งมาก

ผู้เล่นทุกคนมี **สมุดพก** ติดตัวในช่องขวาสุดของแถบล่าง ข้างในมีวิธีเล่น คำสั่ง แผนผังห้อง และประโยค "อ๋อ!" ที่ได้จากแต่ละห้อง สมุดเล่มนี้ทิ้งไม่ได้และไม่หายเมื่อตาย

![ผลค้นหาในห้อง 4](docs/images/search.jpg)

### ฟอนต์ภาษาไทย

ฟอนต์ปกติของ Minecraft วาดสระบน สระล่าง และวรรณยุกต์แยกออกมาเป็นตัวต่างหาก อ่านยาก ตอนเข้าพิพิธภัณฑ์ครั้งแรก เกมจะถามว่าจะรับ resource pack ฟอนต์ไทยไหม กด **Yes** แล้วข้อความจะเป็นแบบในภาพข้างบน ไม่รับก็ยังเล่นได้ครบทุกอย่าง

ฟอนต์นี้ดัดแปลงจาก [Kanit](https://github.com/cadsondemak/kanit) (SIL Open Font License) เปลี่ยนเฉพาะช่วงอักษรไทย อักษรอื่นยังเป็นฟอนต์ของ Minecraft เหมือนเดิม วรรณยุกต์จะอยู่สูงเสมอ เพราะ Minecraft จัดตำแหน่งตามสระบนให้ไม่ได้

## ลองเล่นในเครื่องตัวเอง

ต้องมี Java 21 และ Minecraft Java Edition **1.21.11**

1. ดาวน์โหลดเซิร์ฟเวอร์ Paper 1.21.11 จาก [papermc.io/downloads](https://papermc.io/downloads/paper) วางไว้ในโฟลเดอร์ว่าง ๆ
2. เปิดเซิร์ฟเวอร์ครั้งแรกด้วยคำสั่ง
   ```
   java -Xmx2G -jar paper-1.21.11.jar --nogui
   ```
   เซิร์ฟเวอร์จะปิดเองและสร้างไฟล์ `eula.txt` เปิดไฟล์นั้นแล้วแก้เป็น `eula=true` (เป็นการยอมรับ [ข้อตกลงของ Minecraft](https://aka.ms/MinecraftEULA))
3. ดาวน์โหลด `babel-museum-0.2.0.jar` จากหน้า [Releases](https://github.com/aletheiamask/babel-museum/releases) วางในโฟลเดอร์ `plugins/`
4. เปิดเซิร์ฟเวอร์อีกครั้งด้วยคำสั่งเดิม รอจนขึ้นว่า `Done`
5. เปิด Minecraft 1.21.11 ไปที่ Multiplayer → Direct Connection แล้วพิมพ์ `localhost`

เข้าเกมแล้วจะเกิดที่ห้องโถงทันที เกมจะถามเรื่องฟอนต์ไทย ให้กด Yes แล้วเดินตรงไปข้างหน้าเพื่อเข้าห้อง 1

## ติดตั้งบนเซิร์ฟเวอร์

- รองรับ Paper 1.21.11 และ Java 21
- วาง jar ใน `plugins/` แล้วรีสตาร์ตเซิร์ฟเวอร์
- ปลั๊กอินสร้างโลกให้เองสองใบ คือ `babel_museum` (ห้องโถงถึงห้อง 5) และ `babel_library` (ห้องหกเหลี่ยมของห้อง 4) ทั้งสองโลกสร้างจากโค้ดทั้งหมด ถ้าลบโฟลเดอร์โลกแล้วเปิดใหม่ จะได้โลกเดิมทุกบล็อก
- ในพิพิธภัณฑ์ ผู้เล่นอยู่ในโหมด adventure ทุบหรือวางบล็อกไม่ได้ ไม่หิว ไม่บาดเจ็บ ออกจากพิพิธภัณฑ์แล้วจะได้โหมดเกมเดิมคืน
- ผู้ที่มีสิทธิ์ `babelmuseum.admin` (ค่าเริ่มต้นคือ op) สร้างและทุบบล็อกได้ และคงโหมดเกมของตัวเองไว้

### ตั้งค่า

ไฟล์ `plugins/BabelMuseum/config.yml`

| ค่า | ค่าเริ่มต้น | ความหมาย |
|---|---|---|
| `send-players-to-museum-on-join` | `true` | เข้าเซิร์ฟเวอร์หรือตายแล้วไปเกิดที่ห้องโถงทุกครั้ง ถ้าเซิร์ฟเวอร์มีโลกอื่นที่ผู้เล่นใช้ด้วย ให้ตั้งเป็น `false` แล้วให้ผู้เล่นพิมพ์ `/museum` เอง |
| `thai-font-pack.enabled` | `true` | เสนอ resource pack ฟอนต์ไทยให้ผู้เล่นตอนเข้าพิพิธภัณฑ์ครั้งแรก |
| `thai-font-pack.url` | ว่าง | ว่างไว้ = ดาวน์โหลดจากหน้า Release ของเวอร์ชันนี้ ถ้าวางไฟล์ `babel-museum-thai-font.zip` ไว้ที่อื่นเอง ใส่ลิงก์ที่นี่ |
| `thai-font-pack.sha1` | ว่าง | SHA-1 ของไฟล์ zip ใช้คู่กับ `url` (ว่างได้ แต่เกมจะไม่ตรวจไฟล์และไม่เก็บแคช) |

ถ้าเซิร์ฟเวอร์ตั้ง `resource-pack` ใน `server.properties` ไว้แล้ว ทั้งสองแพ็กใช้ร่วมกันได้

## คำสั่ง

| คำสั่ง | ใช้ทำอะไร |
|---|---|
| `/museum` หรือ `/พิพิธภัณฑ์` | กลับห้องโถง |
| `/notebook` หรือ `/สมุดพก` | เปิดสมุดพก |
| `/ค้นหา <ข้อความ>` หรือ `/search` | หาข้อความในห้องสมุด ใช้ได้เฉพาะอักษร 32 ตัว คือช่องว่าง ก ข ค ง จ ช ด ต ท น บ ป พ ฟ ม ย ร ล ว ส ห อ า เ แ โ ไ ใ ะ ำ ๆ |

## คำถามที่พบบ่อย

**ห้องสมุดเก็บหนังสือทุกเล่มไว้ได้อย่างไร**
ไม่ได้เก็บ หนังสือแต่ละเล่มคำนวณขึ้นตอนเปิดอ่าน จากฟังก์ชันที่ย้อนกลับได้ จึงค้นหาย้อนจากข้อความไปหาที่อยู่ได้ด้วย รายละเอียดอยู่ใน [docs/algorithm.md](docs/algorithm.md)

**ทำไมใช้อักษรไทยแค่ 32 ตัว**
ในเรื่องสั้น ห้องสมุดใช้อักษรแค่ 25 ตัว เราเลือก 32 ตัวเพราะทุกตัวอักษรตรงกับคำถามใช่หรือไม่ใช่ 5 ข้อพอดี (2×2×2×2×2 = 32) ทำให้เกมทายใจของทุกห้องนับแบบเดียวกัน

**ผู้เล่นหลายคนเล่นพร้อมกันได้ไหม**
ได้ กระดานและภาพวาดของแต่ละคนแยกกัน คนอื่นมองไม่เห็น ห้องเรียนทั้งห้องจึงใช้ห้องเดียวกันได้

**ใช้กับ Minecraft เวอร์ชันอื่นได้ไหม**
ตอนนี้ทดสอบกับ 1.21.11 เท่านั้น

## Build จากซอร์ส

```
./gradlew build
```

ได้ไฟล์ที่ `build/libs/babel-museum-<เวอร์ชัน>.jar` และ `build/libs/babel-museum-thai-font.zip` คำสั่งนี้รันเทสต์ทั้งหมดด้วย การออกแบบแต่ละห้องอยู่ใน [docs/concept.md](docs/concept.md)

| โฟลเดอร์ | หน้าที่ |
|---|---|
| `src/main/java/.../core/` | คณิตศาสตร์ล้วน ไม่พึ่ง Minecraft: แปลงข้อความกับตัวเลข ฟังก์ชันสับที่ย้อนกลับได้ ภาพ 16×16 อักษรไทย 32 ตัว และที่อยู่ในห้องสมุด |
| `src/main/java/.../world/` | ตำแหน่งของทุกอย่างในพิพิธภัณฑ์ รูปห้องหกเหลี่ยม และตัวสร้างโลก |
| `src/main/java/.../room/` | กิจกรรมของแต่ละห้อง |
| `src/main/java/.../ui/` | เกมทายใจ สมุดพก และข้อความในแชต |
| `resourcepack/` | ฟอนต์ไทย และสคริปต์ `make_font.py` ที่ใช้ดัดแปลงฟอนต์ |
| `src/test/` | เทสต์ เช่น ตรวจว่าฟังก์ชันสับเป็น bijection โดยไล่ครบทุกค่า |

## ที่มา

- Jorge Luis Borges, *La biblioteca de Babel* (1941) ต้นฉบับยังมีลิขสิทธิ์ ข้อความทั้งหมดในพิพิธภัณฑ์จึงเล่าใหม่ด้วยคำของเราเอง
- [libraryofbabel.info](https://libraryofbabel.info) ของ Jonathan Basile ห้องสมุดบาเบลบนเว็บที่ค้นหาได้
- *Every Icon* ของ John F. Simon Jr. (1997) ต้นแบบของเครื่องไล่ทุกภาพในห้อง 3
- [DotEye/Minecraft-Library-of-Babel](https://github.com/DotEye/Minecraft-Library-of-Babel) ห้องสมุดบาเบลใน Minecraft ที่มีมาก่อน โปรเจกต์นี้เขียนขึ้นใหม่ทั้งหมดและไม่ได้ใช้โค้ดจากที่นั่น

## License

- โค้ด: [MIT](LICENSE)
- ฟอนต์ใน `resourcepack/`: [SIL Open Font License 1.1](resourcepack/thai-font/OFL.txt) ดัดแปลงจาก Kanit
- เอกสารในโฟลเดอร์ `docs/`: [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)

---

## English

**Babel Museum** is a Minecraft exhibition that explains Jorge Luis Borges' short story *The Library of Babel* (1941) by letting players try it, one room at a time. It starts with a 2×2 board that has only 16 patterns and ends in a library of hexagonal rooms that holds every possible book written in a 32-letter Thai alphabet, where players can search for their own text. The point it makes: *in a library that contains everything, finding something meaningful costs as much as writing it.*

It is a plugin for Paper servers. Players join with an unmodified Minecraft Java client. In-game text is in Thai.

### Rooms

1. **Every pattern**: make a 2×2 pattern and find it on a wall that holds all 16.
2. **Out of hand**: race to find a 3×3 pattern among 512 on the floor, then ride a minecart past all 65,536 4×4 patterns.
3. **Picture gallery**: paint a 16×16 wool picture in 16 colours and get its address, which is as long as the picture.
4. **The Library of Babel**: walk the hexagonal rooms, read any book, and `/search` for your own text.
5. **Epilogue**: two doors, "write it yourself" and "search Babel", lead to the same room.

![Room 1](docs/images/room1.jpg)

Each room has a yes/no guessing game; the number of questions it takes is the length of the address. Every player carries a notebook with how-to pages, commands, a map and one takeaway per room. It cannot be dropped or lost on death.

Plain Minecraft draws Thai vowel and tone marks as separate letters. On first entry the server offers a small resource pack with a Thai font (modified from [Kanit](https://github.com/cadsondemak/kanit), OFL); accept it for readable text. Everything still works without it.

### Try it locally

You need Java 21 and Minecraft Java Edition **1.21.11**.

1. Download Paper 1.21.11 from [papermc.io/downloads](https://papermc.io/downloads/paper) into an empty folder.
2. Run `java -Xmx2G -jar paper-1.21.11.jar --nogui` once. It stops and writes `eula.txt`; set `eula=true` to accept the [Minecraft EULA](https://aka.ms/MinecraftEULA).
3. Download `babel-museum-0.2.0.jar` from [Releases](https://github.com/aletheiamask/babel-museum/releases) into `plugins/`.
4. Run the server again and wait for `Done`.
5. In Minecraft 1.21.11 choose Multiplayer → Direct Connection and enter `localhost`.

### Server notes

- Paper 1.21.11, Java 21. The plugin generates two worlds, `babel_museum` and `babel_library`, entirely from code.
- Visitors are kept in adventure mode and cannot build, starve or get hurt; their own game mode comes back when they leave. Players with `babelmuseum.admin` (ops by default) can build.
- `send-players-to-museum-on-join` in `plugins/BabelMuseum/config.yml` (default `true`) sends players to the lobby on join and on respawn. Set it to `false` on servers with other worlds.
- `thai-font-pack.enabled` (default `true`) offers the Thai font pack. Leave `thai-font-pack.url` empty to use the copy on this version's GitHub Release, or point it (with `sha1`) at your own copy of `babel-museum-thai-font.zip`.
- Commands: `/museum`, `/notebook`, `/search <text>` (Thai aliases `/พิพิธภัณฑ์`, `/สมุดพก`, `/ค้นหา`).

### Build

`./gradlew build` produces `build/libs/babel-museum-<version>.jar` and runs the tests. How the library holds every book without storing any is explained in [docs/algorithm.md](docs/algorithm.md) (Thai).

### License

Code: MIT. Documentation in `docs/`: CC BY 4.0. Font in `resourcepack/`: SIL OFL 1.1, modified from Kanit. This is an independent implementation that uses no code from earlier projects.
