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
 * 仅 OpenAPI 文档；额外积分失效请求体（ExtraPointActivityPutController.updateStatusInvalid，@FlexibleBody required=false）。
 * **query 首个非空白值先取，body 同名键覆盖**。仅读取 activity_id 一键。
 * activity_id 空白 → 422「未查询到更新数据」；非数字字符串 → 422「参数「activity_id」格式不正确」；查无/回读 null → 同「未查询到更新数据」。
 */
@Schema(name = "PromotionsExtraPointInvalidBody")
public class PromotionsExtraPointInvalidBodyDoc {

	@Schema(description = "活动 ID（**必填**；空白 → 422「未查询到更新数据」；非数字 → 422「参数「activity_id」格式不正确」；本地化）", example = "1")
	public Object activity_id;

}
