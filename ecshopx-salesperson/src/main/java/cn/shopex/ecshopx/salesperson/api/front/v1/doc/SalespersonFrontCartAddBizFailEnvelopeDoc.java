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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导购购物车新增**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>可证文案（控制器与服务内硬编码，按校验顺序）：
 * <ul>
 *   <li>**您的账号有误** —— session_salesperson_id 或 salesperson_id ≤0</li>
 *   <li>**企业信息有误** —— 控制器：auth.company_id ≤0（此处走 **400**，见 ParamFail 信封）；
 *       服务层 requirePresent 的同名文案走 422（本端点 filter 恒带该键，实际不可达）</li>
 *   <li>**购物车商品有误** —— item_id 缺失/null/空串（**未传该 query 参数即命中**）</li>
 *   <li>**无效商品** —— 商品行查无、跨公司，或门店商品行缺失且商品自身 distributor_id 不匹配</li>
 *   <li>**库存不足** —— 校验库存 &lt; 本次 num（门店行 is_total_store 非 true 时取门店库存，否则取平台库存）</li>
 *   <li>**加入购物车的数据有误** —— num ≤0 且购物车中**尚无**该行</li>
 *   <li>**未查询到更新数据** —— 更新时行丢失或 UPDATE 影响行数 ≤0</li>
 * </ul>
 */
@Schema(
		name = "SalespersonFrontCartAddBizFailEnvelope",
		description = "导购购物车新增业务失败信封（HTTP 200，data.status_code=422）")
public class SalespersonFrontCartAddBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontCartAddBizFailDataDoc data;

	@Schema(name = "SalespersonFrontCartAddBizFailData")
	public static class SalespersonFrontCartAddBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举的可达分支）", example = "购物车商品有误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}