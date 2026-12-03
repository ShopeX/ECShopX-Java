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
 * 仅 OpenAPI 文档；取消组合商品业务失败信封（HTTP 仍 200）：message-only ResourceException，
 * 类级 resource=DINGO → {"data":{message,status_code:422}}（无 code 键）。
 * **服务 catch-all**：查无/主表或子行 UPDATE 0 行/关联行缺失/重查失败/任何异常统一 →「取消失败」
 * （**复用 promotions.limit.cancel_failed 文案**，本地化）；控制器 path id 非正整数亦同文案。
 */
@Schema(name = "PromotionsPackageCancelBizFailEnvelope")
public class PromotionsPackageCancelBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsPackageCancelBizFailDataDoc data;

}