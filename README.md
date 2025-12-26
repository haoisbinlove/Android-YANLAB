# YANLAB

```text
YANLAB/
├─ app/                              # Android 应用
│  └─ src/main/
│     ├─ java/com/yanlab/app/        # 业务代码
│     │  ├─ data/
│     │  ├─ domain/
│     │  ├─ presentation/
│     │  └─ service/
│     ├─ res/                        # 资源（drawable/raw/xml 等）
│     └─ assets/                     # 资源（help/prompt/study/tech-learning 等）
├─ moodwall-server/                  # 可选后端
│  ├─ docker-compose.yml
│  └─ src/main/kotlin/com/yanlab/moodwall/
├─ gradle.properties                 # 仅保留非敏感默认值
├─ settings.gradle.kts
└─ build.gradle.kts
```
