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
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取优惠券简易列表成功信封（标准 ApiResult，DiscountCardController.getEasyDiscountList）。
 * **data 直接为行数组**（无 pagers/total_count 包装）；无数据时空数组。
 * 分页 page <1 归一 1；pageSize 缺省 30、≤0 → 30、>500 → 500；排序 end_date ASC, card_id DESC。
 * 只读查询，无写库/异步/第三方副作用。
 */
@Schema(name = "DiscountCardEasyListSuccessEnvelope")
public class DiscountCardEasyListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "优惠券简易列表（直接数组；无数据时空数组）")
	public List<DiscountCardEasyListRowDoc> data;
}