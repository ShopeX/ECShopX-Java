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
 * 仅 OpenAPI 文档；删除注册促销业务失败信封（HTTP 仍 200）：
 * ResourceException(「删除的数据不存在」, **嵌入 500**) → 类级 DINGO → {"data":{message,status_code:500}}（无 code 键）。
 * 触发：id 空白/非数字、company+distributor 类型+id DELETE 0 行（硬编码中文，统一文案）。
 */
@Schema(name = "PromotionsRegisterDistributorDeleteBizFailEnvelope")
public class PromotionsRegisterDistributorDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PromotionsRegisterDistributorDeleteBizFailDataDoc data;

}