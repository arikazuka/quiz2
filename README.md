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

Endpoint: <https://cabe8f1fbb0670fee510.free.beeceptor.com/products>. მისი მისამართი წერია `gradle.properties`-ში (`kalata.baseUrl`), მონაცემები კი ფაილში [`mock/products.json`](mock/products.json).

უფასო endpoint-ს დღეში 50 მოთხოვნის ლიმიტი აქვს და რეგისტრაციის გარეშე 30 დღეში იშლება. ასეთ დროს აპი არ ჩერდება: `BundledFallbackInterceptor` იმავე JSON-ს აპში ჩადებული ფაილიდან აბრუნებს. თუ ინტერნეტი საერთოდ არ არის, ეკრანზე ჩანს შეცდომა და ღილაკი „Try again“.

ახალი endpoint-ის შესაქმნელად:

1. შექმენით CRUD route მისამართით `/products` გვერდზე <https://beeceptor.com/crud-api/>.
2. `mock/products.json`-ის თითოეული ობიექტი გააგზავნეთ `POST /products` მოთხოვნით.
3. ახალი მისამართი ჩაწერეთ `gradle.properties`-ში.

## ლიცენზიები

- პროდუქტების სურათები: [Fluent Emoji](https://github.com/microsoft/fluentui-emoji), MIT
- შრიფტი: [Urbanist](https://github.com/coreyhu/Urbanist), SIL Open Font License 1.1

ტექსტები დევს საქაღალდეში [`licenses`](licenses).
