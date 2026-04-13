from fastapi import Request
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from starlette.exceptions import HTTPException as StarletteHTTPException


def error_response(status_code: int, message: str) -> JSONResponse:
    return JSONResponse(
        status_code=status_code,
        content={"success": False, "error": {"code": status_code, "message": message}},
    )


async def starlette_http_exception_handler(request: Request, exc: StarletteHTTPException) -> JSONResponse:
    message = str(exc.detail) if exc.detail is not None else "Request failed"
    return error_response(exc.status_code, message)


async def request_validation_exception_handler(request: Request, exc: RequestValidationError) -> JSONResponse:
    message = "Validation failed"
    if exc.errors():
        first_error = exc.errors()[0]
        message = first_error.get("msg", message)
    return error_response(422, message)


async def unhandled_exception_handler(request: Request, exc: Exception) -> JSONResponse:
    return error_response(500, "Internal server error")
