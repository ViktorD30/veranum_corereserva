import json
import os
import re
import boto3

s3 = boto3.client("s3")


def lambda_handler(event, context):

    bucket = os.environ["BUCKET_COMPROBANTES"]
    procesados = []

    for registro in event["Records"]:

        mensaje = json.loads(registro["body"])

        evento_id = mensaje["eventoId"]

        if not re.fullmatch(r"[A-Za-z0-9_-]{1,100}", evento_id):
            raise ValueError("Identificador de evento invalido")

        if mensaje["tipoEvento"] != "RESERVA_CREADA":
            raise ValueError("Tipo de evento no permitido")

        comprobante = {
            "eventoId": evento_id,
            "tipoEvento": mensaje["tipoEvento"],
            "reservaId": mensaje["reservaId"],
            "habitacionId": mensaje["habitacionId"],
            "fechaIngreso": mensaje["fechaIngreso"],
            "fechaSalida": mensaje["fechaSalida"],
            "costoTotal": mensaje["costoTotal"],
            "estadoReserva": mensaje["estado"],
            "estadoProcesamiento": "PROCESADO"
        }

        carpeta = "pruebas" if mensaje.get("prueba") is True else "comprobantes"

        nombre_archivo = f"{carpeta}/{evento_id}.json"

        s3.put_object(
            Bucket=bucket,
            Key=nombre_archivo,
            Body=json.dumps(
                comprobante,
                ensure_ascii=False,
                indent=4
            ).encode("utf-8"),
            ContentType="application/json"
        )

        procesados.append(evento_id)

        print(json.dumps({
            "mensaje": "Comprobante generado correctamente",
            "eventoId": evento_id,
            "archivo": nombre_archivo
        }))

    return {
        "estado": "OK",
        "mensajesProcesados": len(procesados),
        "eventos": procesados
    }
