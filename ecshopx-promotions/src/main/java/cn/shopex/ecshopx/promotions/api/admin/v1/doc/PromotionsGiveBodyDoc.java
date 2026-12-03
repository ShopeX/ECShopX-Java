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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；后台发券请求体（GivePromotionsController.give，@FlexibleBody Map required=true，空 body → 422「请求体不能为空」）。
 * **query 首个非空白值先取，body 同名键覆盖**。读取 userids/couponsids 两键。
 * parseRequiredLongArray：null/空串/空集合/元素空/非数字/≤0 → 422（userids「请选择用户」/couponsids「请选择优惠券」）；
 * 支持逗号分隔字符串、数组（Number/数字串元素）、单个正数。
 */
@Schema(name = "PromotionsGiveBody")
public class PromotionsGiveBodyDoc {

	@Schema(description = "目标会员用户 ID（**必填**；逗号分隔串/数组/单个正数；空/非法/≤0 → 422「请选择用户」）", example = "2,3")
	public Object userids;

	@Schema(description = "优惠券卡 ID（**必填**；格式同 userids；空/非法/≤0 → 422「请选择优惠券」）", example = "10")
	public Object couponsids;

}
