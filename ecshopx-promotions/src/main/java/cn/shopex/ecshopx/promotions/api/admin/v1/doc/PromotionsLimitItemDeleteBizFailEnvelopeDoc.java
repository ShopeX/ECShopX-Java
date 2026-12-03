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
 * 仅 OpenAPI 文档；删除限购商品业务失败信封（HTTP 仍 200）：message-only ResourceException，
 * 类级 resource=DINGO → {"data":{message,status_code:422}}（无 code 键）。
 * 触发：item_id 缺失/空白/＜1/非数字 →「商品ID错误」；distributor_id 同条件 →「店铺ID错误」（本地化）。
 */
@Schema(name = "PromotionsLimitItemDeleteBizFailEnvelope")
public class PromotionsLimitItemDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsLimitItemDeleteBizFailDataDoc data;

}