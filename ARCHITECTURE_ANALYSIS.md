# MultiModuleExample Mimari Analizi

Bu doküman, `msemihyaman/MultiModuleExample` projesinin mimari yapısını analiz eder ve aynı yaklaşımı başka bir projeye taşımak için uygulanabilir bir referans sunar.

## 1) Genel Mimari Yaklaşım

Proje, **katmanlı + multi-module** bir Android mimarisi kullanıyor:

- `app`: Uygulama giriş noktası ve modülleri bir araya getiren katman
- `presentation`: UI (Jetpack Compose) + ViewModel
- `domain`: İş kuralları (use-case) + repository kontratları + domain modelleri
- `data`: Remote/Local veri kaynakları + repository implementasyonları + DI provider’ları
- `core`: Ortak altyapı ve paylaşılan bileşenler (ör. `Resource`, tema)

Bu yapı, klasik bağımlılık yönünü korur: **UI dış katmanda, iş kuralları merkezde, veri erişimi ise altyapı katmanında**.

---

## 2) Modüller ve Sorumlulukları

## `app` modülü

**Amaç:** Uygulamanın çalıştırılabilir (application) kabuğu.

- `MultiModuleApplication`:
  - `@HiltAndroidApp` ile Hilt başlatılır.
- `MainActivity`:
  - `@AndroidEntryPoint`
  - Compose root kurulur, `ExampleDataView()` çağrılır.

`app`, diğer modülleri birleştirir: `presentation`, `domain`, `data`, `core`.

## `presentation` modülü

**Amaç:** Ekran durumu yönetimi ve kullanıcı etkileşimi.

- `ExampleDataView` (Compose ekranı)
  - `hiltViewModel()` ile ViewModel alır.
  - Duruma göre loading/error/data render eder.
- `ExampleDataViewModel`
  - `GetExampleDataUseCase` bağımlılığı alır.
  - `StateFlow<ExampleDataState>` ile UI state yayınlar.
  - `Resource` tipine göre UI state günceller.
- `ExampleDataState`
  - `isLoading`, `data`, `error` alanları.

## `domain` modülü

**Amaç:** İş kurallarının framework’ten mümkün olduğunca bağımsız tutulması.

- `ExampleDataRepository` (interface)
  - Domain’in veriyi nasıl istediğini tanımlar.
- `GetExampleDataUseCase`
  - Repository’den gelen sonucu işler.
  - Örnekte `Success` geldiğinde `description` alanını `uppercase()` yapar.
- `ExampleDataModel`
  - Domain modeli.

## `data` modülü

**Amaç:** Verinin nereden geldiğiyle ilgili tüm teknik detayları izole etmek.

- **Remote**
  - `MultiModuleExampleApi` (Retrofit)
  - `ExampleDataDTO`
- **Local**
  - `AppDatabase` (Room)
  - `ExampleDao`
  - `ExampleEntity`
- **Repository implementasyonu**
  - `ExampleDataRepositoryImpl`
  - Cache-first + remote fetch + local update + flow ile tekrar yayın modeli
- **DI**
  - `AppModule` üzerinden Retrofit, Room, Dao, Repository binding/provision

## `core` modülü

**Amaç:** Modüller arası tekrar kullanılabilir ortak parçalar.

- `Resource<T>` sealed class (`Success`, `Error`, `Loading`)
- Ortak Compose tema dosyaları (`ui/theme`)

---

## 3) Bağımlılık Yönü (Dependency Rule)

Pratikte modül bağımlılıkları:

- `app` -> `presentation`, `domain`, `data`, `core`
- `presentation` -> `domain`, `core`
- `domain` -> `core`
- `data` -> `domain`, `core`
- `core` -> (bağımsız ortak katman)

Bu dağılım ile:
- `presentation`, `data` implementasyon detaylarını bilmez.
- `domain`, repository’nin gerçek implementasyonundan bağımsızdır.
- `data`, domain kontratını gerçekleştirir.

---

## 4) Uçtan Uca Veri Akışı

Örnek akış (`ExampleDataView` ekranı):

1. Kullanıcı ekranı açar veya butona basar.
2. `ExampleDataViewModel.getExampleData()` çağrılır.
3. `GetExampleDataUseCase.getExampleData()` tetiklenir.
4. Use-case, `ExampleDataRepository` kontratı üzerinden veriyi ister.
5. `ExampleDataRepositoryImpl`:
   - Room’dan snapshot okur.
   - Cache varsa `Success` emit eder, yoksa `Loading` emit eder.
   - API çağrısı yapar, sonucu Room’a yazar.
   - Room `Flow`’unu `Resource.Success/Error` olarak tekrar emit eder.
6. ViewModel `Resource` durumunu `ExampleDataState`’e çevirir.
7. Compose UI state’i observe edip loading/error/data görünümünü gösterir.

---

## 5) DI (Hilt) Organizasyonu

- Application seviyesinde Hilt açılışı: `@HiltAndroidApp`
- Activity injection: `@AndroidEntryPoint`
- ViewModel injection: `@HiltViewModel`
- Modül bazlı provider: `data/di/AppModule`
- Repository interface (`domain`) -> implementation (`data`) çözümü Hilt tarafından yapılır.

Bu yapı, test edilebilirlik ve bağımlılıkların merkezi yönetimi açısından uygundur.

---

## 6) Bu Mimariyi Başka Projeye Taşıma Rehberi

## A) Modülleme Stratejisi

Yeni projede minimum şu modüller önerilir:

- `app`
- `core`
- `domain`
- `data`
- `presentation`

Domain’in uygulama/framework bağımlılıklarını minimumda tutmak hedeflenmelidir.

## B) Katman Kuralları

- Presentation sadece use-case’leri çağırır.
- Domain sadece kontrat/model/iş kuralı içerir.
- Data yalnızca domain kontratlarını implemente eder.
- Mapping (DTO <-> Domain <-> Entity) data katmanında tutulur.

## C) Akış Standardı

- Use-case çıktısı `Flow<Resource<T>>` gibi tek tip bir sonuç modeliyle sunulmalı.
- ViewModel katmanı, bu sonucu UI state’e çevirmeli.
- UI sadece state render etmeli; iş kuralı taşımamalı.

## D) Ölçeklenebilirlik için Öneriler

- Her feature için `presentation` içinde ayrı paket/feature klasörü oluşturun.
- Data katmanında feature bazlı repository implementasyonları kullanın.
- Domain’de her iş aksiyonu için bağımsız use-case sınıfı kullanın.
- Core’da hata modeli, result wrapper, ortak extension/util setlerini standardize edin.

---

## 7) AI Yardımıyla Aynı Mimarinin Kurulması (Önerilen Çalışma Şekli)

AI destekli geliştirmede verimi artırmak için:

1. Önce modül ağacını AI’ya net verin (`app/core/domain/data/presentation`).
2. Her katman için sorumlulukları yazılı kurala bağlayın.
3. AI’dan önce kontratları üretmesini isteyin (domain repository + model + use-case).
4. Sonra data implementasyonunu ve mapper’ları ürettirin.
5. Ardından ViewModel ve UI state üretimini yaptırın.
6. Son adımda Compose ekranlarını state odaklı bağlatın.
7. Her adım sonunda AI’dan “bağımlılık yönünü” kontrol etmesini isteyin.

Bu sırayla ilerlemek, katman ihlallerini ve gereksiz bağımlılıkları ciddi oranda azaltır.

---

## 8) Mevcut Projede Dikkat Edilebilecek İyileştirme Noktaları

- `data` katmanında `androidx.compose.foundation.layout.Row` import’u repository içinde kullanılmıyor; temizlenebilir.
- Use-case içinde `uppercase()` locale etkisine karşı iş kuralına göre netleştirilebilir.
- Domain modülündeki Android bağımlılıkları (appcompat/material gibi) uzun vadede sadeleştirilebilir.

Bu notlar mimarinin temel doğruluğunu bozmaz; iyileştirme ve bakım maliyeti açısından değerlidir.

---

## 9) Sonuç

Bu proje, **modüler Clean Architecture yaklaşımının Android/Compose/Hilt/Room/Retrofit kombinasyonuyla uygulanmış sade bir örneği**dir. Aynı yapıyı başka projeye taşımak için en kritik unsur, katman sorumluluklarını ve bağımlılık yönünü bozmadan ilerlemektir.
