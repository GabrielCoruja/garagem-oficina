"""
Prova rápida com a Oficina de pé, o PostgreSQL e o RabbitMQ de verdade.
Um pedido vira retirada e resposta, um carro que passou da quilometragem vira revisão,
e uma mensagem estragada termina na fila de erros depois de três tentativas.
"""
import json
import time
import urllib.error
import urllib.request
import uuid

import pika

API = "http://localhost:3002"


def until(what, test, seconds=60):
    for _ in range(seconds * 2):
        try:
            if test():
                return print("ok:", what)
        except (urllib.error.URLError, ConnectionError):
            pass
        time.sleep(0.5)
    raise SystemExit(f"não aconteceu: {what}")


def call(path, method="GET", body=None, token=None):
    headers = {"Content-Type": "application/json", **({"Authorization": f"Bearer {token}"} if token else {})}
    request = urllib.request.Request(API + path, method=method, headers=headers, data=json.dumps(body).encode() if body else None)
    with urllib.request.urlopen(request) as answer:
        return json.load(answer)


until("a Oficina subiu", lambda: call("/actuator/health/readiness")["status"] == "UP")
token = call("/auth/login", "POST", {"username": "ana", "password": "password"})["token"]

channel = pika.BlockingConnection(pika.ConnectionParameters("localhost")).channel()
spy = channel.queue_declare("", exclusive=True).method.queue
channel.queue_bind(spy, "garage.events", "#")
received = []


def publish(kind, data):
    channel.basic_publish("garage.events", kind, json.dumps({
        "specversion": "1.0", "id": str(uuid.uuid4()), "source": "/garagem/store", "type": kind,
        "time": "2026-12-22T15:00:00.000Z", "datacontenttype": "application/json", "correlationid": "prova", "data": data}))


def arrived(kind):
    while True:
        frame, _, body = channel.basic_get(spy, auto_ack=True)
        if frame is None:
            return any(message["type"] == kind for message in received)
        received.append(json.loads(body))


publish("order.created", {"orderId": "pedido-1", "items": [{"sku": "BRK-PAD", "quantity": 2}]})
until("o pedido recebeu a resposta", lambda: arrived("stock.reserved"))
stock = {part["sku"]: part["stock"] for part in call("/parts", token=token)}
assert stock["BRK-PAD"] == 4, stock

publish("rental.finished", {"rentalId": 7, "licensePlateId": "YZA-3456", "carName": "Maverick",
                            "distanceKm": 500, "odometerKm": 40060, "finishedAt": "2026-12-22T15:00:00.000Z"})
until("a quilometragem abriu a revisão", lambda: arrived("maintenance.opened"))
order = call("/service-orders", token=token)[0]
call(f"/service-orders/{order['id']}/start", "POST", token=token)
call(f"/service-orders/{order['id']}/finish", "POST", token=token)
until("a revisão pronta virou mensagem", lambda: arrived("maintenance.finished"))

publish("order.created", {"orderId": "estragado"})
until("a mensagem estragada foi para a fila de erros",
      lambda: channel.queue_declare("workshop.dead", passive=True).method.message_count == 1)
print("Tudo certo.")
