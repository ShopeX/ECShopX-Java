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


package cn.shopex.ecshopx.aftersales.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；售后列表 data（恒 2 键 total_count → list）。create_time DESC；join 订单表条件：is_prescription_order 键存在或 order_class 非 loose-empty。
 */
@Schema(name = "AftersalesFrontListData")
public class AftersalesFrontListDataDoc {

	@Schema(description = "过滤后总数", example = "1")
	public Long total_count;

	@Schema(description = "售后行数组（见 AftersalesFrontListRow）")
	public java.util.List<AftersalesFrontListRowDoc> list;
}
