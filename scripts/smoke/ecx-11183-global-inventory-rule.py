#!/usr/bin/env python3
"""ECX-11183 / F-232 店铺全局库存规则冒烟：GET/POST 字段校验 + 版本幂等。

用法：
  python3 scripts/smoke/ecx-11183-global-inventory-rule.py

环境变量（可选）：
  BASE_URL   默认 http://127.0.0.1:18080
  USERNAME   默认 admin
  PASSWORD   默认 Shopex123
  LOGINTYPE  默认 localadmin
  MYSQL_HOST MYSQL_PORT MYSQL_USER MYSQL_PASSWORD MYSQL_DB
             用于测前清理 company_id=1 的全局规则行，保证 AC-001 可测
"""

from __future__ import annotations

import json
import os
import sys
import urllib.error
import urllib.request
from typing import Any

try:
    import pymysql
except ImportError:
    pymysql = None

BASE = os.environ.get("BASE_URL", "http://127.0.0.1:18080").rstrip("/")
USERNAME = os.environ.get("USERNAME", "admin")
PASSWORD = os.environ.get("PASSWORD", "Shopex123")
LOGINTYPE = os.environ.get("LOGINTYPE", "localadmin")
COMPANY_ID = int(os.environ.get("COMPANY_ID", "1"))

PASS = 0
FAIL = 0
SKIP = 0
RESULTS: list[str] = []


def ok(name: str, detail: str = "") -> None:
    global PASS
    PASS += 1
    RESULTS.append(f"PASS  {name}" + (f" — {detail}" if detail else ""))


def fail(name: str, detail: str) -> None:
    global FAIL
    FAIL += 1
    RESULTS.append(f"FAIL  {name} — {detail}")


def skip(name: str, detail: str) -> None:
    global SKIP
    SKIP += 1
    RESULTS.append(f"SKIP  {name} — {detail}")


def req(
    method: str,
    path: str,
    token: str | None = None,
    body: dict[str, Any] | None = None,
) -> tuple[int, dict[str, Any]]:
    data = None if body is None else json.dumps(body).encode("utf-8")
    headers = {"Accept": "application/json"}
    if body is not None:
        headers["Content-Type"] = "application/json"
    if token:
        headers["Authorization"] = f"Bearer {token}"
    request = urllib.request.Request(
        f"{BASE}{path}", data=data, headers=headers, method=method
    )
    try:
        with urllib.request.urlopen(request, timeout=30) as resp:
            raw = resp.read().decode("utf-8")
            return resp.status, json.loads(raw) if raw else {}
    except urllib.error.HTTPError as e:
        raw = e.read().decode("utf-8")
        try:
            payload = json.loads(raw) if raw else {}
        except json.JSONDecodeError:
            payload = {"_raw": raw}
        return e.code, payload


def dig(payload: dict[str, Any]) -> dict[str, Any]:
    data = payload.get("data")
    return data if isinstance(data, dict) else {}


def err_msg(payload: dict[str, Any]) -> str:
    data = dig(payload)
    for key in ("message", "msg", "error"):
        if key in data and data[key]:
            return str(data[key])
        if key in payload and payload[key] and key != "data":
            return str(payload[key])
    # Dingo 422 常见：data 为字符串或 errors
    if isinstance(payload.get("data"), str):
        return payload["data"]
    return json.dumps(payload, ensure_ascii=False)[:300]


def is_dingo_422(status: int, payload: dict[str, Any]) -> bool:
    """Admin Dingo：HTTP 常为 200，业务码在 data.status_code=422。"""
    data = dig(payload)
    code = data.get("status_code")
    if code is None:
        code = payload.get("status_code") or payload.get("code")
    try:
        code_i = int(code) if code is not None else None
    except (TypeError, ValueError):
        code_i = None
    return status in (200, 422) and code_i == 422


def expect_fields(name: str, actual: dict[str, Any], expected: dict[str, Any]) -> None:
    mismatches = []
    for key, want in expected.items():
        got = actual.get(key)
        if got != want:
            mismatches.append(f"{key}: want={want!r} got={got!r}")
    if mismatches:
        fail(name, "; ".join(mismatches))
    else:
        ok(name, f"{len(expected)} fields")


def login() -> str:
    status, payload = req(
        "POST",
        "/api/v1/operator/login",
        body={"username": USERNAME, "password": PASSWORD, "logintype": LOGINTYPE},
    )
    token = dig(payload).get("token")
    if status != 200 or not token:
        fail("login", f"http={status} body={payload}")
        print("\n".join(RESULTS))
        sys.exit(2)
    ok("login", f"company_id claim expected={COMPANY_ID}")
    return str(token)


def reset_global_rule() -> None:
    host = os.environ.get("MYSQL_HOST", "127.0.0.1")
    port = int(os.environ.get("MYSQL_PORT", "3306"))
    user = os.environ.get("MYSQL_USER", "root")
    password = os.environ.get("MYSQL_PASSWORD", "Qiao1234")
    db = os.environ.get("MYSQL_DB", "ecshopx-platform-open")
    if pymysql is None:
        # 退回 mysql CLI
        import subprocess

        sql = f"DELETE FROM inventory_rule_global WHERE company_id={COMPANY_ID};"
        cmd = [
            "mysql",
            f"-u{user}",
            f"-h{host}",
            f"-P{port}",
            "--protocol=TCP",
            db,
            "-e",
            sql,
        ]
        env = os.environ.copy()
        env["MYSQL_PWD"] = password
        try:
            subprocess.run(cmd, check=True, capture_output=True, text=True, env=env)
            ok("reset_global_rule", f"deleted company_id={COMPANY_ID} via mysql cli")
        except Exception as e:  # noqa: BLE001
            skip("reset_global_rule", f"mysql cli failed: {e}")
        return
    conn = pymysql.connect(
        host=host, port=port, user=user, password=password, database=db, charset="utf8mb4"
    )
    try:
        with conn.cursor() as cur:
            cur.execute(
                "DELETE FROM inventory_rule_global WHERE company_id=%s", (COMPANY_ID,)
            )
            conn.commit()
            ok("reset_global_rule", f"deleted rows={cur.rowcount}")
    finally:
        conn.close()


def step1_get_defaults(token: str) -> None:
    status, payload = req("GET", "/api/v1/goods/inventory-rule/global", token=token)
    data = dig(payload)
    if status != 200 or payload.get("code") not in (200, None):
        fail("1.GET defaults http", f"http={status} body={payload}")
        return
    expect_fields(
        "1.GET defaults fields (AC-001)",
        data,
        {
            "online_store_enabled": True,
            "online_warehouse_enabled": False,
            "online_priority": "store_first",
            "offline_store_enabled": True,
            "offline_warehouse_enabled": False,
            "is_custom": False,
            "config_version": 1,
            "updated": None,
        },
    )
    if "offline_priority" in data:
        fail("1.GET no offline_priority field", f"got={data.get('offline_priority')!r}")
    else:
        ok("1.GET no offline_priority field")


def step2_first_save_and_reread(token: str) -> int:
    status, payload = req(
        "POST",
        "/api/v1/goods/inventory-rule/global",
        token=token,
        body={
            "online_store_enabled": True,
            "online_warehouse_enabled": False,
            "offline_warehouse_enabled": False,
        },
    )
    data = dig(payload)
    if status != 200 or payload.get("code") != 200:
        fail("2.POST first save", f"http={status} body={payload}")
        return 0
    expect_fields(
        "2.POST first save response",
        data,
        {"result": True, "is_custom": True, "config_version": 1},
    )
    if data.get("updated") in (None, "", 0):
        fail("2.POST first save updated", f"updated={data.get('updated')!r}")
    else:
        ok("2.POST first save updated", str(data.get("updated")))

    status, payload = req("GET", "/api/v1/goods/inventory-rule/global", token=token)
    data = dig(payload)
    expect_fields(
        "2.GET after first save",
        data,
        {
            "online_store_enabled": True,
            "online_warehouse_enabled": False,
            "online_priority": None,  # 单来源入库清空
            "offline_store_enabled": True,
            "offline_warehouse_enabled": False,
            "is_custom": True,
            "config_version": 1,
        },
    )
    if "offline_priority" in data:
        fail("2.GET no offline_priority field", f"got={data.get('offline_priority')!r}")
    else:
        ok("2.GET no offline_priority field")
    return int(data.get("config_version") or 1)


def step3_validation(token: str, version: int) -> int:
    # 3.1 线上双关
    status, payload = req(
        "POST",
        "/api/v1/goods/inventory-rule/global",
        token=token,
        body={
            "online_store_enabled": False,
            "online_warehouse_enabled": False,
            "config_version": version,
        },
    )
    msg = err_msg(payload)
    if is_dingo_422(status, payload) and "线上渠道至少选择一种库存来源" in msg:
        ok("3.1 ONLINE_SOURCE_REQUIRED", msg)
    else:
        fail("3.1 ONLINE_SOURCE_REQUIRED", f"http={status} msg={msg} body={payload}")

    # 3.2 双来源无优先级
    status, payload = req(
        "POST",
        "/api/v1/goods/inventory-rule/global",
        token=token,
        body={
            "online_store_enabled": True,
            "online_warehouse_enabled": True,
            "config_version": version,
        },
    )
    msg = err_msg(payload)
    if is_dingo_422(status, payload) and "必须选择扣减优先级" in msg:
        ok("3.2 ONLINE_PRIORITY_REQUIRED", msg)
    else:
        fail("3.2 ONLINE_PRIORITY_REQUIRED", f"http={status} msg={msg} body={payload}")

    # 3.3 非法优先级
    status, payload = req(
        "POST",
        "/api/v1/goods/inventory-rule/global",
        token=token,
        body={
            "online_store_enabled": True,
            "online_warehouse_enabled": True,
            "online_priority": "xxx",
            "config_version": version,
        },
    )
    msg = err_msg(payload)
    if is_dingo_422(status, payload) and "优先级无效" in msg:
        ok("3.3 ONLINE_PRIORITY_INVALID", msg)
    else:
        fail("3.3 ONLINE_PRIORITY_INVALID", f"http={status} msg={msg} body={payload}")

    # 3.4 强制 offline_store_enabled
    status, payload = req(
        "POST",
        "/api/v1/goods/inventory-rule/global",
        token=token,
        body={
            "online_store_enabled": True,
            "online_warehouse_enabled": True,
            "online_priority": "warehouse_first",
            "offline_store_enabled": False,
            "offline_warehouse_enabled": True,
            "config_version": version,
        },
    )
    data = dig(payload)
    if status != 200 or payload.get("code") != 200:
        fail("3.4 dual save", f"http={status} body={payload}")
        return version
    new_ver = int(data.get("config_version") or (version + 1))
    ok("3.4 dual save", f"config_version={new_ver}")

    status, payload = req("GET", "/api/v1/goods/inventory-rule/global", token=token)
    data = dig(payload)
    expect_fields(
        "3.4 GET force offline_store + dual fields",
        data,
        {
            "online_store_enabled": True,
            "online_warehouse_enabled": True,
            "online_priority": "warehouse_first",
            "offline_store_enabled": True,  # 强制恒开
            "offline_warehouse_enabled": True,
            "is_custom": True,
            "config_version": new_ver,
        },
    )
    if "offline_priority" in data:
        fail("3.4 GET no offline_priority field", f"got={data.get('offline_priority')!r}")
    else:
        ok("3.4 GET no offline_priority field")
    return new_ver


def step4_version(token: str, version: int) -> int:
    # 4.1 缺 version
    status, payload = req(
        "POST",
        "/api/v1/goods/inventory-rule/global",
        token=token,
        body={
            "online_store_enabled": True,
            "online_warehouse_enabled": False,
        },
    )
    msg = err_msg(payload)
    if is_dingo_422(status, payload) and "缺少库存规则版本" in msg:
        ok("4.1 CONFIG_VERSION_REQUIRED", msg)
    else:
        fail("4.1 CONFIG_VERSION_REQUIRED", f"http={status} msg={msg} body={payload}")

    # 4.2 版本冲突
    before, before_payload = req(
        "GET", "/api/v1/goods/inventory-rule/global", token=token
    )
    before_data = dig(before_payload)
    status, payload = req(
        "POST",
        "/api/v1/goods/inventory-rule/global",
        token=token,
        body={
            "online_store_enabled": True,
            "online_warehouse_enabled": False,
            "offline_warehouse_enabled": False,
            "config_version": max(1, version - 1) if version > 1 else 999999,
        },
    )
    msg = err_msg(payload)
    if is_dingo_422(status, payload) and "已被他人修改" in msg:
        ok("4.2 CONFIG_VERSION_CONFLICT", msg)
    else:
        fail("4.2 CONFIG_VERSION_CONFLICT", f"http={status} msg={msg} body={payload}")

    after_status, after_payload = req(
        "GET", "/api/v1/goods/inventory-rule/global", token=token
    )
    after_data = dig(after_payload)
    if before == 200 and after_status == 200 and after_data == before_data:
        ok("4.2 conflict keeps server data")
    else:
        fail(
            "4.2 conflict keeps server data",
            f"before={before_data} after={after_data}",
        )

    # 4.3 正确版本保存 +1
    status, payload = req(
        "POST",
        "/api/v1/goods/inventory-rule/global",
        token=token,
        body={
            "online_store_enabled": True,
            "online_warehouse_enabled": False,
            "offline_warehouse_enabled": False,
            "config_version": version,
        },
    )
    data = dig(payload)
    if status == 200 and data.get("config_version") == version + 1:
        ok("4.3 version increment", f"{version} -> {version + 1}")
        return version + 1
    fail("4.3 version increment", f"http={status} body={payload}")
    return version


def step5_truthy(token: str, version: int) -> int:
    status, payload = req(
        "POST",
        "/api/v1/goods/inventory-rule/global",
        token=token,
        body={
            "online_store_enabled": "1",
            "online_warehouse_enabled": "true",
            "online_priority": "store_first",
            "offline_warehouse_enabled": 1,
            "config_version": version,
        },
    )
    data = dig(payload)
    if status != 200 or payload.get("code") != 200:
        fail("5.truthy save", f"http={status} body={payload}")
        return version
    new_ver = int(data.get("config_version") or (version + 1))
    status, payload = req("GET", "/api/v1/goods/inventory-rule/global", token=token)
    data = dig(payload)
    expect_fields(
        "5.truthy loose bool parse",
        data,
        {
            "online_store_enabled": True,
            "online_warehouse_enabled": True,
            "online_priority": "store_first",
            "offline_warehouse_enabled": True,
            "config_version": new_ver,
        },
    )
    return new_ver


def main() -> int:
    print(f"BASE={BASE} COMPANY_ID={COMPANY_ID}")
    token = login()
    reset_global_rule()
    step1_get_defaults(token)
    version = step2_first_save_and_reread(token)
    version = step3_validation(token, version)
    version = step4_version(token, version)
    step5_truthy(token, version)
    # AC-005 环境难造：标记跳过
    skip("6.AC-005 read failure no default mask", "需人为制造 DB/权限异常，本脚本不覆盖")

    print("\n===== ECX-11183 smoke report =====")
    print("\n".join(RESULTS))
    print(f"\nTOTAL pass={PASS} fail={FAIL} skip={SKIP}")
    return 1 if FAIL else 0


if __name__ == "__main__":
    sys.exit(main())
