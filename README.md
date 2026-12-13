
# E-Commerce Web Uygulaması

## Proje Amacı
Bu projenin amacı; müşterilerin ürünleri ve kategorileri inceleyebildiği, alışveriş sepeti yönetebildiği, ödeme ve kargo seçenekleriyle sipariş oluşturabildiği; yöneticilerin (`Admin`) ise ürün, kategori, stok ve sipariş durumlarını yönetebildiği, ilişkisel veritabanı destekli ve nesne yönelimli tasarım desenleri içeren bir web uygulaması geliştirmektir.

## Özellikler
- **Kullanıcı Rolleri ve Yetkilendirme:** `Admin` ve `Customer` rolleri, kayıt/giriş işlemleri, profil yönetimi ve rol bazlı ekran/işlem erişimi.
- **Ürün ve Kategori Yönetimi (CRUD):** Kategori bazlı ürün listeleme, yeni ürün/kategori ekleme, güncelleme, silme ve stok takibi.
- **Sepet ve Sipariş Yönetimi:** Kalıcı alışveriş sepeti (`CartItem`), adet güncelleme/silme, ödeme yöntemi seçimi, kargo seçeneği ve sipariş oluşturma/takip akışı.
- **Nesne Yönelimli Yapı ve Tasarım Desenleri:** `BaseEntity` ve `User` soyut sınıfları ile Singleton, Factory, Observer, State, Builder ve Strategy tasarım desenleri.
- **Kalıcı Veri Saklama:** İlişkisel veritabanı tabloları, JPA/Hibernate eşlemesi ve uygulama yeniden başlatıldığında verilerin korunması.

## Kullanılan Teknolojiler
- **Dil ve Çatı:** Java, Spring Boot, Spring MVC
- **Veri Erişimi ve Veritabanı:** Spring Data JPA (Hibernate), İlişkisel Veritabanı (MySQL)
- **Arayüz:** Thymeleaf, HTML5, CSS3
- **Derleme ve Bağımlılık Yönetimi:** Apache Maven (`pom.xml`, `mvnw` / `mvnw.cmd`)

## Kurulum ve Çalıştırma Adımları
   ## Ön Gereksinimler
- Java Development Kit (JDK): JDK 17 veya üzeri sürüm kurulu olmalıdır.
- Apache Maven: Sistemde kurulu Maven veya proje dizinindeki Maven Wrapper (./mvnw veya mvnw.cmd).
- İlişkisel Veritabanı: MySQL Server (veya application.properties dosyasında tanımlı kalıcı veritabanı sunucusu).
   ## Veritabanı ve Uygulama Yapılandırması
- src/main/resources/application.properties dosyasında veritabanı bağlantı bilgileri ve kalıcılık ayarları aşağıdaki gibi yapılandırılır:
spring.datasource.url=jdbc:mysql://localhost:3306/ecommerce_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=[VERITABANI_SIFRESI]
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
server.port=8080
- Not: Uygulama kapatılıp yeniden açıldığında verilerin korunması için spring.jpa.hibernate.ddl-auto değerinin 'update' (veya 'validate') olarak ayarlandığından emin olunmalıdır; 'create' veya 'create-drop' kullanılmamalıdır.
  ##Projeyi Çalıştırma Adımları
- Adım 1 (Proje Dizinine Geçiş): Terminal veya komut satırında proje kök dizinine (pom.xml dosyasının bulunduğu klasör) gidin.
- Adım 2 (Derleme ve Başlatma): Windows için 'mvnw.cmd spring-boot:run', macOS/Linux için './mvnw spring-boot:run' komutunu çalıştırın (veya IDE üzerinden EcommerceApplication.java sınıfını başlatın).
- Adım 3 (Uygulamaya Erişim): Tarayıcı üzerinden http://localhost:8080 adresine gidin.

Ekip Üyeleri ve GitHub Profilleri

Betül: https://github.com/btlszn

Bennu: https://github.com/bennudal07

Ceyda: https://github.com/CeydaAyaz
