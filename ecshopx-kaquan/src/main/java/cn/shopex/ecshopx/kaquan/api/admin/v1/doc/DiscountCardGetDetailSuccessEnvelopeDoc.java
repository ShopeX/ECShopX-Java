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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取卡券明细成功信封（标准 ApiResult，DiscountCardController.getDiscountCardDetail）。
 * data 为详情聚合 Map（{@code DiscountCardKaquanDetailFacadeService.loadDetailInternal} + 控制器展示层转换），
 * 字段见 {@link DiscountCardGetDetailDataDoc}。只读，无写库/异步/第三方副作用。
 */
@Schema(name = "DiscountCardGetDetailSuccessEnvelope")
public class DiscountCardGetDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "卡券模板详情（含关联聚合与展示层转换）")
	public DiscountCardGetDetailDataDoc data;
}