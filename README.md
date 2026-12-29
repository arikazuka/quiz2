# Kalata

სასურსათო მაღაზიის Android აპი ორი ეკრანით: პროდუქტების **ლისტი** და პროდუქტის **დეტალები**.

## რა გამოიყენება

| მოთხოვნა | სად არის |
| --- | --- |
| Single Activity | `MainActivity.kt` |
| NavHost, NavController | `ui/navigation/KalataNavHost.kt` |
| OkHttp, Retrofit | `di/AppContainer.kt`, `data/remote/ProductApi.kt` |
| ViewModel | `ui/products/ProductListViewModel.kt`, `ui/details/ProductDetailsViewModel.kt` |
| Repository Pattern | `data/repository/` |
| Data Class | `data/model/`, `data/remote/ProductDtos.kt` |
| StateFlow | `uiState` ორივე ViewModel-ში, `BasketRepository.kt` |
| SharedFlow | `events` ორივე ViewModel-ში (ერთჯერადი შეტყობინებები) |

UI დაწერილია Jetpack Compose-ით.

## გაშვება

გახსენით პროექტი Android Studio-ში და დააჭირეთ Run-ს. საჭიროა Android SDK 36; აპი მუშაობს Android 8.0-დან (API 26).

ტესტები:

```bash
./gradlew testDebugUnitTest
```

## ბექი (Beeceptor)

აპი ორ მოთხოვნას აგზავნის:

- `GET /products`: პროდუქტების სია
- `GET /products/{id}`: ერთი პროდუქტი

პასუხები აღწერილია ფაილში [`mock/products.json`](mock/products.json).

სანამ Beeceptor-ის მისამართი მითითებული არ არის, debug ვერსია პასუხებს ამავე ფაილიდან კითხულობს. Beeceptor-ზე გადასართავად:

1. შექმენით CRUD route მისამართით `/products` გვერდზე <https://beeceptor.com/crud-api/>.
2. `mock/products.json`-ის თითოეული ობიექტი გააგზავნეთ `POST /products` მოთხოვნით.
3. ჩაწერეთ endpoint-ის მისამართი `gradle.properties`-ში, ბოლოში `/`-ით:

```properties
kalata.baseUrl=https://my-endpoint.free.beeceptor.com/
```

უფასო გეგმას დღეში 50 მოთხოვნის ლიმიტი აქვს.

## ლიცენზიები

- პროდუქტების სურათები: [Fluent Emoji](https://github.com/microsoft/fluentui-emoji), MIT
- შრიფტი: [Urbanist](https://github.com/coreyhu/Urbanist), SIL Open Font License 1.1

ტექსტები დევს საქაღალდეში [`licenses`](licenses).
