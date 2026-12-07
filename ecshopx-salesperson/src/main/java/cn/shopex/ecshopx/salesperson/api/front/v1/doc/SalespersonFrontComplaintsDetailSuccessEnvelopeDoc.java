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
import java.util.List;

/**
 * 仅 OpenAPI 文档；投诉详情成功信封（salesperson front
 * SalespersonController.getSalespersonComplaintsDetail → SalespersonComplaintsDetailService
 * → SalemanCustomerComplaintSwgRowConverter.toRow）。
 *
 * <p>**外层不是标准 ApiResult**：返回 {@code Map.of("data", …)} —— **只有 data，无 code/msg**。
 *
 * <p>**data 两种形态**：
 * <ul>
 *   <li>命中 → **21 键投诉记录对象**（与「提交投诉」同一转换器）；</li>
 *   <li>**path id 无有效值（空白或字面 "0"）**，或按 (user_id, company_id, id) **查无** →
 *       **data 为空数组 []**（不是 {}、不是 null）。</li>
 * </ul>
 *
 * <p>查询限定 **user_id + company_id + id**，因此只能看自己的投诉。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "SalespersonFrontComplaintsDetailSuccessEnvelope",
		description = "投诉详情成功信封（**外层只有 data**；命中 21 键对象，未命中/ID 无效为 []）")
public class SalespersonFrontComplaintsDetailSuccessEnvelopeDoc {

	@Schema(
			description = "投诉记录（21 键）；**path id 空白/\"0\" 或查无时为空数组 []**",
			oneOf = {
				SalespersonFrontComplaintsCreateSuccessEnvelopeDoc.SalespersonFrontComplaintsCreateDataDoc.class,
				List.class
			})
	public Object data;
}