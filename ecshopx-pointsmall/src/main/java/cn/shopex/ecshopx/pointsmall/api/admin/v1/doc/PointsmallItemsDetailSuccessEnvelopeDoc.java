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

package cn.shopex.ecshopx.pointsmall.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取商品详情成功信封（**标准 ApiResult**，ItemsController.getItemsDetail:737）。
 * data = 商品详情对象（normal 79 键上限 / services 73 键上限，见 PointsmallItemsDetailData）。
 * 查无/公司不符/item_type 非 normal・services → Resource「获取商品信息有误，请确认商品ID.」→ HTTP 200 嵌入 422。
 * 副作用：无（只读 + intro 组件补全查询）；GET 不触发 @ShopLog。@Activated(routeAlias="pointsmall.goods.items.detail")。
 */
@Schema(name = "PointsmallItemsDetailSuccessEnvelope")
public class PointsmallItemsDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "商品详情（normal 79 键上限 / services 73 键上限）")
	public PointsmallItemsDetailDataDoc data;
}