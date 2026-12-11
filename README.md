# Car Rental Service (тема A7)

Консольное приложение для проката автомобилей на Java. Итоговый проект по курсу Java OOP (SFT6207).

## Возможности
- Добавление авто четырёх типов (легковой, люкс, грузовик, мотоцикл) и клиентов
- Выдача авто в аренду и возврат; штраф за просрочку (дни × цена × 1.5)
- Список авто с сортировкой (по цене, году, марке), поиск по марке и типу
- Три тарифа: стандартный, скидка за долгий срок, выходной (паттерн Strategy)
- Отчёты: выручка по типам, топ-3 авто, просроченные аренды, список клиентов
- Данные сохраняются в папку `data/` (CSV) и загружаются при следующем запуске

## Требования
Java 17 или новее.

## Запуск
```
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out app.Main
```
В Windows (PowerShell): `javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName`
Либо откройте папку в IntelliJ IDEA, пометьте `src` как Sources Root и запустите `app.Main`.
Если русский текст в консоли отображается «квадратиками», запускайте из IntelliJ или выполните `chcp 65001`.

При первом запуске создаются демо-данные (4 авто, 2 клиента, одна закрытая и одна просроченная аренда).

## Структура
| Пакет | Содержимое |
|---|---|
| `model` | `Vehicle` (abstract) → `Car` → `LuxuryCar`, `Truck`, `Motorcycle`, `Customer`, `Rental`, интерфейсы `Identifiable`, `Rentable`, enum `VehicleType` |
| `exception` | `VehicleNotAvailableException`, `InvalidRentalPeriodException`, `EntityNotFoundException` |
| `repository` | `Repository<T>` (generic), `InMemoryRepository<T>`, `FileStorage` |
| `service` | `RentalService`, `PricingStrategy` и три реализации |
| `app` | `Main`, `ConsoleMenu` |

UML-диаграмма классов: `docs/car_rental_uml.puml` (PlantUML; PNG/PDF экспортировать для сдачи).

## Скриншоты
_Добавьте сюда 2–3 скриншота работы программы (меню, оформление аренды, отчёт)._

## Авторы
_Имя(ена) участника(ов) команды._
