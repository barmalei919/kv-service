# KV gRPC Service

gRPC сервис на Java для хранения пар ключ-значение в Tarantool 3.2.x.

## API

| Метод | Описание |
|-------|----------|
| `put(key, value)` | Сохраняет/перезаписывает значение для ключа |
| `get(key)` | Возвращает значение по ключу |
| `delete(key)` | Удаляет запись по ключу |
| `range(key_since, key_to)` | Стримит пары ключ-значение из диапазона |
| `count()` | Возвращает кол-во записей в БД |

## Стек

- Java 17
- gRPC / Protobuf
- Tarantool 3.2.x
- tarantool-java-sdk 1.5.0

## Запуск через Docker Compose

```bash
docker-compose up --build
```

Сервис поднимется на порту `9090`, Tarantool на `3301`.

## Запуск вручную

### 1. Запустить Tarantool

```bash
tarantool tarantool/init.lua
```

### 2. Собрать и запустить сервис

```bash
mvn clean package -DskipTests
java -jar target/kv-service-1.0-SNAPSHOT-jar-with-dependencies.jar
```

### Переменные окружения

| Переменная | По умолчанию | Описание |
|------------|-------------|----------|
| `TARANTOOL_HOST` | `localhost` | Хост Tarantool |
| `TARANTOOL_PORT` | `3301` | Порт Tarantool |
| `TARANTOOL_USER` | `admin` | Пользователь |
| `TARANTOOL_PASSWORD` | `secret` | Пароль |
| `GRPC_PORT` | `9090` | Порт gRPC сервера |

## Схема данных (спейс KV)

```lua
{
    { name = 'key',   type = 'string' },
    { name = 'value', type = 'varbinary', is_nullable = true }
}
```

Первичный индекс `TREE` по полю `key` — обеспечивает лексикографическую сортировку для метода `range`.

## Проверка через grpcurl

```bash
# put
grpcurl -plaintext -d '{"key":"hello","value":"d29ybGQ="}' localhost:9090 kv.KvService/Put

# get
grpcurl -plaintext -d '{"key":"hello"}' localhost:9090 kv.KvService/Get

# delete
grpcurl -plaintext -d '{"key":"hello"}' localhost:9090 kv.KvService/Delete

# range
grpcurl -plaintext -d '{"key_since":"a","key_to":"z"}' localhost:9090 kv.KvService/Range

# count
grpcurl -plaintext -d '{}' localhost:9090 kv.KvService/Count
```

## Заметки

- Метод `range` использует TREE-индекс, поэтому работает эффективно даже при 5 000 000 записей — итерация начинается с нужного ключа, а не скан всей таблицы.
- `put` и `get` корректно обрабатывают `null` в поле `value` через флаг `value_is_null` в proto.
