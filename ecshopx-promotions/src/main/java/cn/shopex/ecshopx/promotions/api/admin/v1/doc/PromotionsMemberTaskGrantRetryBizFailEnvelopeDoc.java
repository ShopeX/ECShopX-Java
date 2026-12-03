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
 * 仅 OpenAPI 文档；会员任务补发奖励业务失败信封（HTTP 仍 200）：
 * ResourceException(嵌入 404) → {"data":{message,status_code:404}}；BadRequestException（DINGO_422）→
 * {"data":{message,status_code:422}}（均无 code 键）。
 */
@Schema(name = "PromotionsMemberTaskGrantRetryBizFailEnvelope")
public class PromotionsMemberTaskGrantRetryBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsMemberTaskGrantRetryBizFailDataDoc data;

}