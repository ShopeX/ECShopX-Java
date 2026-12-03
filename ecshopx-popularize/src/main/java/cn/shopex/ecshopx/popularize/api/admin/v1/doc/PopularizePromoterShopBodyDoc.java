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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新推广员店铺状态请求体（PromoterController.updatePromoterShop，@FlexibleBody Map）。
 * **双通道：同名 query 非空白值优先于 body**。读取 user_id/status/reason 三键。
 * user_id 均空白/非数字/≤0 → 422「参数错误」。status 均缺失默认 "0"；
 * LeadingNumberParser 前导数字解析（无前导数字→0）clamp int 存储，**不校验 0-4 枚举**。
 * reason 可选（query 非空白优先，否则 body 非 null 即取，trim 后非空白才更新）。
 */
@Schema(name = "PopularizePromoterShopBody", description = "店铺状态更新请求体（query 同名非空白值优先）")
public class PopularizePromoterShopBodyDoc {

	@Schema(description = "推广员的会员用户 ID（query 空白时取 body；parseLong>0，否则嵌入 422「参数错误」）", example = "2")
	public Object user_id;

	@Schema(
			description = "目标开店状态（query 空白时取 body；均缺失默认 0；前导数字解析 clamp int，不校验枚举；语义 0 未开店 1 已开店 2 申请中 3 禁用 4 审核拒绝）",
			example = "1")
	public Object status;

	@Schema(description = "审核拒绝原因（可选；trim 后非空白才写入 reason 列，否则保留原值）", example = "资料不全")
	public Object reason;
}