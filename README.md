#  SyncGuard
### High-Performance Bulk Data Ingestion Engine

**Turning large CSV imports into validated, reliable database operations.**

SyncGuard is a Spring Boot application that handles bulk customer data ingestion with automated validation, duplicate detection and optimized PostgreSQL batch operations.

Built to explore the engineering challenges behind large-scale data imports — performance, data integrity and efficient database interaction.

###  What It Does

- **Bulk Ingestion** — Upload large customer datasets through REST APIs.
- **Data Validation** — Identify invalid records before database insertion.
- **Duplicate Detection** — Perform bulk ID lookups to prevent duplicate imports.
- **Batch Persistence** — Insert records using JDBC batch operations.
- **Import Analytics** — Track processing time, imported records and validation failures.

###  Tech Stack

`Java 21` · `Spring Boot` · `PostgreSQL` · `Spring Data JPA` · `JdbcTemplate` · `Redis` · `Docker`

###  Performance Testing

Tested with datasets of up to **50,000 records**.

| Records | Imported | Rejected |
|---:|---:|---:|
| 10,000 | 9,900 | 100 |
| 25,000 | 24,750 | 250 |
| 50,000 | 49,500 | 500 |

**Latest 50K benchmark:**

| Processing stage | Time |
|---|---:|
| Parsing & Validation | 1.328 s |
| Duplicate Lookup | 2.093 s |
| Database Save | 2.742 s |
| **Total** | **6.165 s** |

*Benchmark timings are environment-dependent. Duplicate lookup batch-size optimization is still being evaluated.*

### 🔄 Processing Pipeline

```text
CSV Upload
    ↓
Parsing & Validation
    ↓
Bulk Duplicate Detection
    ↓
Valid Record Collection
    ↓
JDBC Batch Insertion
    ↓
PostgreSQL
    ↓
Import Performance Report
```

### 🐳 Run with Docker

```bash
git clone https://github.com/sriyamahapatra/SyncGuard.git
cd SyncGuard
docker compose up -d --build
```

Configure database credentials in `.env` before starting.

**Health Check:** `http://localhost:8080/actuator/health`

### 🗺️ What's Next?

- [ ] Streaming CSV processing
- [ ] Asynchronous import execution
- [ ] Kafka-based job processing
- [ ] Retry and failure recovery
- [ ] Real-time import monitoring
- [ ] React dashboard
- [ ] Cloud deployment

---

**Built by [Sriya Mahapatra](https://github.com/sriyamahapatra)**

[Portfolio](https://sriya-mahapatra.vercel.app)
