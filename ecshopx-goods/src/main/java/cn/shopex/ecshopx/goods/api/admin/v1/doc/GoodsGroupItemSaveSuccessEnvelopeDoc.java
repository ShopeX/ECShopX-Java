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

/**
 * 仅 OpenAPI 文档；保存分组商品成功信封（标准 ApiResult，ItemsGroupController.saveGroupItem）。
 * 证据：控制器 data={items_group:服务返回行}；{@code entityToItemsGroupMap} 恒 7 键
 * id/company_id/regionauth_id/group_key/remark（null → ""）/created/updated。
 * 副作用（事务）：group_id 缺省 → INSERT items_group（group_key=widget-{pages_template_id 或时间戳}，remark=""）；
 * items_group_rel_item 差量同步（删移除/插新增，group_type=widget，item_id=0）；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsGroupItemSaveSuccessEnvelope")
public class GoodsGroupItemSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果")
	public GoodsGroupItemSaveDataDoc data;

	@Schema(name = "GoodsGroupItemSaveData")
	public static class GoodsGroupItemSaveDataDoc {

		@Schema(description = "分组行（新建或既有）")
		public GoodsGroupItemSaveRowDoc items_group;
	}

	@Schema(name = "GoodsGroupItemSaveRow", description = "分组行（items_group；entityToItemsGroupMap 7 键）")
	public static class GoodsGroupItemSaveRowDoc {

		@Schema(description = "分组 ID（新建为自增 ID）", example = "1")
		public Long id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "区域 ID", example = "1")
		public Long regionauth_id;

		@Schema(description = "分组键（新建 widget-{pages_template_id 或时间戳}；既有原值）", example = "widget-100")
		public String group_key;

		@Schema(description = "备注（null → \"\"；新建 \"\"）", example = "")
		public String remark;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;
	}
}