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
 * 仅 OpenAPI 文档；删除满减满折——提前结束分支 data（恒 1 键 status Boolean）。
 * true=结束成功；**false=UPDATE 影响 0 行（事务 setRollbackOnly，仍 HTTP 200 成功信封）**。
 * 副作用：活动 end_time/updated=now + 活动商品 end_time/updated=now + 删促销标签；afterCommit 导购上架 Job + 活动事件。
 */
@Schema(name = "PromotionsMarketingDeleteEndData")
public class PromotionsMarketingDeleteEndDataDoc {

	@Schema(description = "提前结束结果（true 成功；false 更新 0 行回滚）", example = "true")
	public Boolean status;

}
