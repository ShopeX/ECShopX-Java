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
 * 仅 OpenAPI 文档；更新商品标签成功信封（标准 ApiResult，ItemsTagsController.updateTags）。
 * data 为更新后标签行（见 GoodsTagsUpdateRow）。
 * 副作用（事务）：items_tags update（tag_name/tag_color/font_color/front_show/updated；description 仅键存在时）
 * + 多语言分片 upsert（仅 tag_name/description 键存在时，afterTagUpdate 按键分别 upsert）；
 * 类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "GoodsTagsUpdateSuccessEnvelope")
public class GoodsTagsUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后标签行")
	public GoodsTagsUpdateRowDoc data;
}