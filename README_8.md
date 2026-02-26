# 🛒 Market Management System

> Strategy Pattern kullanan, toplu indirim destekli market yönetim sistemi.

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Level](https://img.shields.io/badge/Level-Intermediate-yellow?style=for-the-badge)
![Pattern](https://img.shields.io/badge/Design-Strategy_Pattern-purple?style=for-the-badge)

---

## 📌 Özellikler
- Ürün ekleme / stok yönetimi
- Sepete ürün ekleme / çıkarma
- Toplu alım indirimi (Strategy Pattern)
- Düşük stok uyarısı
- Fiş oluşturma ve dosyaya kaydetme
- Kategori ve isim bazlı arama

## 🧠 Öğrenilen Kavramlar
- **Strategy Design Pattern** — `PricingStrategy` interface
- `Interface` ile esnek fiyatlandırma
- `LinkedHashMap` ile sıralı koleksiyon
- Stream API — `merge`, `filter`, `mapToDouble`
- File I/O — fiş kaydetme

## 🚀 Nasıl Çalıştırılır?
```bash
javac MarketSystem.java
java MarketSystem
```

## 📸 Örnek Çıktı
```
✅ 2x Süt 1L sepete eklendi. (57.00 TL)
✅ 12x Su 1.5L sepete eklendi. (122.40 TL) ← %15 indirim!
❌ 'Makarna 500g' için yeterli stok yok!

========== FİŞ ==========
TOPLAM : 247.50 TL
ÖDENEN : 300.00 TL
PARA ÜS: 52.50 TL
```

---
👩‍💻 **Bengü Gedik** | [GitHub](https://github.com/bengu-dev) | [LinkedIn](https://www.linkedin.com/in/bengü-gedik-82a8b8272/)
