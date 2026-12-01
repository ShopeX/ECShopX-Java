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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；查询分组商品成功信封（标准 ApiResult，ItemsGroupController.getGroupItems）。
 * 证据：{@code ItemsGroupGetGroupItemsService.listGoodsIdsByGroupId}——data 恒 1 键 goods_id（Long 数组）；
 * 过滤 items_group_rel_item：group_id + company_id（ECX-10946 公司隔离），id 倒序分页；
 * group_id 缺失/无关联 → 空数组。page 钳制 ≥1；pageSize 钳制 1..200（缺省 100）。
 */
@Schema(name = "GoodsGroupItemsGetSuccessEnvelope")
public class GoodsGroupItemsGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分组商品数据（恒 1 键）")
	public GoodsGroupItemsGetDataDoc data;

	@Schema(name = "GoodsGroupItemsGetData")
	public static class GoodsGroupItemsGetDataDoc {

		@Schema(description = "分组内商品 SPU ID 列表（Long 数组；id 倒序；无关联恒 []）", example = "[11,12]")
		public List<Long> goods_id;
	}
}