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

package cn.shopex.ecshopx.kujiale.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；绑定成功新建的关联行（KujialeDesignerWorksBindItemService.relToRowMap）。
 * 表 kujiale_designer_works_item_rel（@MpTable）；created/updated 为插入时刻 epoch 秒；
 * goods_bn 取商品 Items.goodsBn（可 null）；id 为插入后主键回填。
 */
@Schema(name = "KujialeBindItemRow", description = "新建关联行（固定 6 键）")
public class KujialeBindItemRowDoc {

	@Schema(description = "关联记录 ID（插入后回填）", example = "1")
	public Long id;

	@Schema(description = "商品 ID", example = "7")
	public Long item_id;

	@Schema(description = "设计师作品 ID", example = "design-1")
	public String design_id;

	@Schema(description = "商品货号（Items.goods_bn，可 null）", nullable = true, example = "BN-7")
	public String goods_bn;

	@Schema(description = "创建时间（epoch 秒，插入时刻）", example = "1780848000")
	public Integer created;

	@Schema(description = "更新时间（epoch 秒，插入时刻）", example = "1780848000")
	public Integer updated;
}