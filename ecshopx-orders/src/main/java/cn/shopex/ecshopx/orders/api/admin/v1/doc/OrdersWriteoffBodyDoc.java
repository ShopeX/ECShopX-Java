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
 * 仅 OpenAPI 文档；自提核销请求体（OrderController.orderWriteoff）。仅读 1 键 pickupcode：
 * **body 非空白值优先，其次 query pickupcode**（mergeWriteoffPickupcode:1187-1204；均空 → null）。
 * 提货码开关开启（Redis pickupcode_status 真值且 order_class≠community）时**必填**：
 * null/空白/\"0\"/parseLong=0 → Resource「提货码必填!」嵌入 422；
 * 校验消费 Redis 短信提货码（OrderPickupSmsRedisVerifyService，错误 → 422「提货码验证错误」）；
 * 提货人手机号缺失（service 族 service_orders.mobile→assoc.mobile；normal 族 normal_orders.mobile）→ 422「提货人手机号不存在」。
 * 开关关闭时本键忽略。
 */
@Schema(name = "OrdersWriteoffBody")
public class OrdersWriteoffBodyDoc {

	@Schema(description = "提货码（开关开启时必填；**body 非空白值优先于 query pickupcode**；"
			+ "null/空白/\"0\"/数值 0 → 嵌入 422「提货码必填!」；Redis 短信码校验失败 → 422「提货码验证错误」；开关关闭忽略）",
			example = "123456")
	public Object pickupcode;
}