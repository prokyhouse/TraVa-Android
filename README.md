# TraVa
Приложение для тех, кто любит фильмы и сериалы. 
[Сервис](https://play.google.com/store/apps/details?id=ru.myitschool.travamd&hl), который позволяет просматривать даты выходов фильмов, коллекции, рейтинги (IMDb), описания фильмов, а также список актеров.

[Скачать в Google Play](https://play.google.com/store/apps/details?id=ru.myitschool.travamd&hl)

## Авторы

<img src="https://habrastorage.org/webt/xn/wq/r_/xnwqr_c12neoliwun446oljbewq.png" alt="Кирилл Прокофьев" align="left" width="150"/>

**★ Кирилл Прокофьев**  
*Бакалавр ФИТ НГУ 2023 | Compuer Science and System design*  
*МАГИСТР ПИН ИТМО 2026 | Мобильные и облачные технологии*  
*Призер чемпионата кибербезопасности Kaspersky CyberHeroes 2016*  
*Победитель регионального тура конкурса проектов «IT ШКОЛА SAMSUNG» в 2017 году*   
*Победитель конкурса «Школа VR 360» 2018*   
*Участник Лаборатории ШИФТ 2020/21 по направлению iOS Development*   

E-mail:  prokyhouse@gmail.com

Telegram: [@kprokofyev](https://t.me/kprokofyev)

Senior iOS Developer, Middle Project manager, ex-дизайнер,
Swift, Java, C#-разработчик


## О проекте
<img src="https://play-lh.googleusercontent.com/iu4ToTkaqYQs1fjCR3eltWIXS0Pud9f8h-3jkCBcWF2SVhh8MRfd-nRhA3q556_PVQ=s360" alt="[logo]" align="left" width="150"/>

    В далеком 2017 я очень увлекался Java и мобильной разработкой. 
    Так, в рамках моего проекта, родился сервис "TraVa" - Android приложение для любителей кино и сериалов, 
    ставший ТОП-1 в конкурсе IT-Школы SAMSUNG в регионе и ТОП-20 в стране.
    Хоть на данный момент проект TraVa уже давно закрыт, приложение всё еще доступно в Google Play, 
    и я с самыми светлыми воспоминаниями делюсь с вами кодом этого проекта.
   
## Сроки выхода проекта

1.0 - 18 июн. 2017 г.

1.0.1 - 22 июн. 2017 г.

   [1.0.2](https://play.google.com/store/apps/details?id=ru.myitschool.travamd&hl) - 28 июн. 2017 г.
   
2.0 - 07 дек. 2026 г.

## Скриншоты

<img src="https://play-lh.googleusercontent.com/V0ymP4QHBCZmAzdYfFYxC5YIuoW6zbfuJBnC6bdqm22UcfBji4TloK3WbHtaWWqWakqh=w1440-h620" alt="[]" align="center" width="200"/> <img src="https://play-lh.googleusercontent.com/rP88lRrQS0BlZPtNJ1AOdt0Y-X6plCREE7WQkRtgAk-wbypLvhby6ui7jjeSTQzjbAI=w1440-h620" alt="[]" align="center" width="200"/> <img src="https://play-lh.googleusercontent.com/IbYebJWp0EZoU96cW6rgR6VzF3cZklTPKXxC6Cp7U2CUnkqHKDIGd3BrIWqqwieJUDOj=w1440-h620" alt="[]" align="center" width="200"/> 

## TraVa 2.0

В 2026 году приложение переписано на Kotlin и Jetpack Compose с использованием Claude и Codex. Сценарии версии 1.0.3 сохранены, интерфейс переведён на Material 3 со светлой и тёмной темой, данные берутся из The Movie Database (TMDB).

Минимальная версия — Android 5.0.

<img src="docs/screenshots/home-ru.jpg" alt="Главная" width="200"/> <img src="docs/screenshots/grid-ru.jpg" alt="Лучшие фильмы" width="200"/> <img src="docs/screenshots/movie-dark-ru.jpg" alt="Карточка фильма в тёмной теме" width="200"/>

### Стек

- **Язык:** Kotlin 2.4
- **UI:** Jetpack Compose, Material 3, Navigation Compose
- **Архитектура:** MVI — `State` / `Intent` / `Effect`, `ViewModel` + `StateFlow`
- **DI:** Koin
- **Сеть:** Retrofit 3, kotlinx.serialization, TMDB API v3
- **Изображения:** Coil 3
- **Сборка:** Gradle (Kotlin DSL, version catalog), Android Gradle Plugin 9.1
- **Тесты:** JUnit 4

## Как запустить локально

Понадобятся Android Studio с Android SDK Platform 37 и ключ TMDB API v3 (бесплатно: [themoviedb.org/settings/api](https://www.themoviedb.org/settings/api)).

1. Склонируйте репозиторий:
   ```bash
   git clone https://github.com/prokyhouse/TraVa-Android.git
   ```
2. Добавьте ключ в `local.properties` в корне проекта. Файл не попадает в git, `sdk.dir` Android Studio допишет сама:
   ```properties
   tmdb.apiKey=ВАШ_КЛЮЧ
   ```
   Вместо этого можно задать переменную окружения `TMDB_API_KEY`.
3. Откройте проект в Android Studio и запустите конфигурацию `app` на эмуляторе или устройстве. Или из терминала:
   ```bash
   ./gradlew :app:installDebug
   ```
