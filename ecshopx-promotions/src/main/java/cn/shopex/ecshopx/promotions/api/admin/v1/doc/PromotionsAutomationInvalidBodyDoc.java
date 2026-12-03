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
 * 仅 OpenAPI 文档；活动失效请求体（ActivityPromotionsController.updateStatusInvalid，@FlexibleBody required=false）。
 * **query 首个非空白值先取，body 同名键覆盖**。仅读取 activity_id 一键。
 * activity_id 空白/非数字/≤0/查无/更新 0 行/回读失败 → 422（本地化文案见 BizFail）。
 */
@Schema(name = "PromotionsAutomationInvalidBody")
public class PromotionsAutomationInvalidBodyDoc {

	@Schema(description = "活动 ID（**必填正整数**；空白/非数字/≤0 → 422「未查询到更新数据」）", example = "1")
	public Object activity_id;

}
