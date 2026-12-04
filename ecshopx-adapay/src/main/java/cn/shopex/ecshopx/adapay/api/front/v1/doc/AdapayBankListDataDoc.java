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


package cn.shopex.ecshopx.adapay.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；银行列表 data（恒 2 键 LinkedHashMap 顺序 total_count → list）。
 * bank_name 非空白 → **contains LIKE %name%（不转义 %/_，与话题列表前缀 LIKE 不同）**；无租户过滤（全表）。total 先 selectCount；page_size ≤0 → **全量返回（忽略分页）**；无排序（DB 自然序）。
 */
@Schema(name = "AdapayBankListData")
public class AdapayBankListDataDoc {

	@Schema(description = "过滤后总数（selectCount）", example = "1")
	public Long total_count;

	@Schema(description = "银行行数组（见 AdapayBankListRow；page_size≤0 全量）")
	public java.util.List<AdapayBankListRowDoc> list;
}
