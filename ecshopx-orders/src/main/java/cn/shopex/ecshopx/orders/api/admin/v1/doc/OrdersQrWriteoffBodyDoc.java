/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；扫码核销请求体（OrderController.orderWriteoffQR:3675-3714，仅读 code 1 键）。
 * 双通道：@FlexibleBody body 先入 + **query code 参数 trim 非空白且非 "0" 时覆盖 body.code**（query 优先，与其他端点相反）。
 * 校验（requireNonEmptyQrCode:3716-3744）：**必填**——null/集合/Map/数组/布尔 → 422「code参数必填」；
 * 字符串 trim、Number → longValue 字符串化；空白/\"0\" → 422「code参数必填」。
 * 解析：Redis GET orderziticode:{code} → 订单 ID（无映射/非法 → 422「核销码已过期」）；
 * code 前 6 位前导数字须等于订单 ziti_code（否则 422「核销自提订单有误」）。
 */
@Schema(name = "OrdersQrWriteoffBody")
public class OrdersQrWriteoffBodyDoc {

	@Schema(
			description = "核销码（**必填**；自提码前缀+随机串的二维码内容；query code 非空白且非 \"0\" 时优先于 body；"
					+ "null/布尔/集合/对象/空白/\"0\" → 422「code参数必填」；Redis 映射过期 → 422「核销码已过期」）",
			example = "123456abcdef")
	public Object code;
}