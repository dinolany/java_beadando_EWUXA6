# Spring MVC Demo - Magyar dokumentáció

## Projekt áttekintése

Ez egy **Spring Boot REST API** alkalmazás hallgatók, oktatók, kurzusok és tanszékek kezeléséhez. A projektben demonstrációra kerül a **szinkronizált entitásoknak egymásra vonatkozó kezelése**, valamint a **robusztus hibakezelés** az alkalmazás egészén.

---

## Projekt szerkezete

```
src/main/java/com/example/springmvcdemo/
├── SpringMvcDemoApplication.java          (alkalmazás indítási pont)
├── common/
│   ├── GlobalExceptionHandler.java        (központi hibakezelés)
│   ├── EntityNotFoundException.java       (hiányzó erőforrás)
│   └── DomainValidationException.java     (üzleti logika hiba)
├── department/
│   ├── Department.java                    (entitás: tanszék)
│   ├── DepartmentController.java          (REST végpontok)
│   ├── DepartmentService.java             (üzleti logika)
│   ├── DepartmentRepository.java          (adatbázis hozzáférés)
│   └── DepartmentDto.java                 (DTO validációkkal)
├── instructor/
│   ├── Instructor.java
│   ├── InstructorController.java
│   ├── InstructorService.java
│   ├── InstructorRepository.java
│   └── InstructorDto.java
├── course/
│   ├── Course.java
│   ├── CourseController.java
│   ├── CourseService.java
│   ├── CourseRepository.java
│   └── CourseDto.java
└── student/
    ├── Student.java
    ├── StudentController.java
    ├── StudentService.java
    ├── StudentRepository.java
    └── StudentDto.java
```

---

## Package elrendezése

### `common` - Közös komponensek
- **GlobalExceptionHandler**: REST végpontokon fellépő kivételeket uniformizált JSON-ba konvertálja
- **EntityNotFoundException**: 404 Not Found (hiányzó entitás)
- **DomainValidationException**: 400 Bad Request (üzleti logika sérti a szabályokat)

### `department` - Tanszék modul
- Tanszékek létrehozása, módosítása, törlése
- Oktatók lista kezelése a tanszéken belül
- **Szabály**: Tanszék nem törölhető, amíg vannak rá rendelt oktatók

### `instructor` - Oktató modul
- Oktatók felügyelete
- Tanszékhez és kurzusokhoz való hozzárendelés
- Szinkronizáció a tanszékkel (bidirectional)

### `course` - Kurzus modul
- Kurzusok maximum hallgatói számának kezelése
- Oktató és hallgatók szinkronizációja
- **Szabály**: Hallgatók száma nem lehet több a `maxStudents` limittől

### `student` - Hallgató modul
- Hallgatók regisztrációja
- Kurzusokra való jelentkezés
- **Szabály**: Nem lehet túljegyeztetni a kurzusokat (kapacitásvizsgálat)

---

## Hibakezelés

Az alkalmazás **GlobalExceptionHandler** segítségével egységesen kezeli az összes kivételt:

### HTTP státuszkódok és hibatípusok

| Státusz | Hiba típus | Oka |
|---------|-----------|-----|
| **201** | Created | Sikeres erőforrás létrehozás |
| **200** | OK | Sikeres módosítás / lekérés |
| **204** | No Content | Sikeres törlés |
| **400** | Bad Request | Validáció hiba vagy üzleti logika sérti szabályokat |
| **404** | Not Found | Erőforrás nem létezik |
| **500** | Internal Server Error | Váratlan szerverhiba |

### Válasz formátum hibákhoz

```json
{
  "status": 404,
  "error": "Course not found with id: 999"
}
```

Validációs hibáknál:
```json
{
  "status": 400,
  "error": "Validation failed",
  "fieldErrors": {
    "neptunCode": "Neptun code must be 6 uppercase alphanumeric characters",
    "gpa": "GPA must be at most 5.0"
  }
}
```

Üzleti logika hibáknál:
```json
{
  "status": 400,
  "error": "Course is full for id: 1"
}
```

---

## Validációs szabályok

### Student (Hallgató)
- `neptunCode`: 6 nagybetűs alfanumerikus karakter (pl. ABC123)
- `fullName`: Max 80 karakter, kötelező
- `semester`: Minimum 1
- `gpa`: 1.0 - 5.0 között
- `scholarship`: Boolean, kötelező

### Course (Kurzus)
- `code`: Max 20 karakter, kötelező
- `title`: Max 100 karakter, kötelező
- `credit`: Minimum 1
- `maxStudents`: Minimum 1
- **Kapacitásvizsgálat**: Hallgatók száma ≤ maxStudents

### Instructor (Oktató)
- `fullName`: Max 80 karakter, kötelező
- `email`: Érvényes email formátum
- `experienceYears`: Minimum 0
- `salary`: > 0

### Department (Tanszék)
- `name`: Max 80 karakter, kötelező
- `building`: Max 80 karakter, kötelező
- `establishedYear`: Minimum 1900
- **Törlési szabály**: Nincsenek oktatók hozzárendelve

---

## Szinkronizáció és konzisztencia

Az entitások **bidirectional** kapcsolatokkal rendelkeznek:

- **Tanszék ↔ Oktató**: Oktató módosításakor a tanszék automatikusan frissül
- **Oktató ↔ Kurzus**: Kurzus módosításakor az oktató adatai frissülnek
- **Kurzus ↔ Hallgató**: Hallgató kurzushoz való hozzárendelése szinkronizálódik

**Megvalósítás**: Minden service osztályban `syncXxxMembership()` metódusok gondoskodnak az entitások közötti konzisztencia fenntartásáról.

---

## Futtatás és tesztelés

### Alkalmazás indítása
```bash
mvn spring-boot:run
```

### REST API Postman collection
A `postman/` mappa tartalmazza:
- `spring-mvc-demo.postman_collection.json` - API végpontok + szcenáriók
- `spring-mvc-demo.local.postman_environment.json` - Környezeti változók

**Szcenáriók**:
- `Scenario - Capacity and Exceptions`: Kapacitásvizsgálat, törlés, validációs és üzleti logika hibák

---

## Technológiák

- **Spring Boot 4.0.6**
- **Spring Web** (REST API)
- **Spring Data JPA** (ORM)
- **Jakarta Validation** (Bean Validation)
- **Lombok** (boilerplate csökkentés)
- **H2 Database** (in-memory teszteléshez)

---

## Megjegyzések

- Az összes service osztály **szinkronizált** (`synchronized`) módszereket használ az egyidejű hozzáférések kezeléséhez
- A DTÓk (`Data Transfer Objects`) **validációs annotációkat** tartalmaznak (`@NotBlank`, `@Min`, `@Pattern`, stb.)
- A hibakezelés **exception-based**, amely REST-API-knak kedvez (már HTTP státuszkódok és JSON válaszok)

