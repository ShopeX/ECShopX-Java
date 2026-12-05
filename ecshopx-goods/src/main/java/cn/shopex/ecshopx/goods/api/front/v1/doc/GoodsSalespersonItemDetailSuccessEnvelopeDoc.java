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

package cn.shopex.ecshopx.goods.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导购商品详情成功信封（标准 ApiResult）。SalespersonItemsDetailServiceImpl.execute：软失败 {item_id:0}（不抛 422）。
 * 类级 @QywxSalespersonAuth 企微导购会话。副作用：cur 缺省插 CNY 行；其余只读。
 */
@Schema(name = "GoodsSalespersonItemDetailSuccessEnvelope")
public class GoodsSalespersonItemDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "详情 data（allOf 详情行+导购覆盖；无效 → 仅 {item_id:0}）")
	public GoodsSalespersonItemDetailDataDoc data;
}
