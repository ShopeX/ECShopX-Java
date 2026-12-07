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

package cn.shopex.ecshopx.theme.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；装修组件 params（**动态键容器**：PHP 序列化解码后的配置对象，
 * 语言分表命中时整体改用译文；键集由装修配置决定）。
 *
 * <p>**服务端固定写入 3 键**：user_id / distributor_id / e_activity_id（来自请求与 claims）。
 * **name 与 base 是 config 数组的准入条件**（二者同时存在该组件才进 config）。
 *
 * <p>按组件名追加/覆写的键（证据 PagesTemplateDecoratorContentService / HandlerService / FilterService）：
 * <ul>
 *   <li>goodsScroll / goodsGrid：**more**（是否还有更多）+ **data**（分页切片并富化后的商品数组）</li>
 *   <li>goodsGridTab：**list**（tab 集合；**可能是对象（键为 tab 标识）或数组**，保持配置原形态；
 *       传 weapp_setting_id 时只保留键等于 goods_grid_tab_id 的那个 tab）</li>
 *   <li>shop：data 内每行合并门店窄投影 5 键</li>
 *   <li>contentpart：data.data[].children[] 中 name=shop 的 data 行同样合并门店 5 键</li>
 *   <li>store：data 内每行覆写 name/logo 并富化 items；**seletedTags** 覆写为商品标签行数组</li>
 *   <li>nearbyShop：**seletedTags** 覆写为门店标签行数组</li>
 *   <li>coupon（仅 config 副本）：**data**（缺失补 []）+ **voucher_package**（按卡券包是否存在过滤）</li>
 * </ul>
 *
 * <p>会员标签过滤会移除 params.meber_tags（原文拼写）并剔除不匹配组件，过程键不残留。
 */
@Schema(
		name = "ThemeFrontPagesTemplateParams",
		description = "装修配置对象（动态键；固定追加 user_id/distributor_id/e_activity_id，按组件类型追加见描述）")
public class ThemeFrontPagesTemplateParamsDoc {

	@Schema(description = "组件名（**config 准入键之一**；goodsScroll/goodsGrid/goodsGridTab/contentpart/shop/store/nearbyShop/coupon 等）", example = "goodsScroll")
	public String name;

	@Schema(description = "组件基础配置（**config 准入键之一**；键集由装修配置决定）", example = "{\"title\":\"推荐商品\"}")
	public Map<String, Object> base;

	@Schema(description = "当前会员 ID（**固定写入**；匿名为 0）", example = "102")
	public Long user_id;

	@Schema(description = "当前门店 ID（**固定写入**；缺省 0）", example = "0")
	public Integer distributor_id;

	@Schema(description = "员工购活动 ID（**固定写入**；缺省 0）", example = "0")
	public Long e_activity_id;

	@Schema(
			description = "**条件键（goodsScroll/goodsGrid）**：是否还有更多（(page-1)*page_size+本页条数 < 全量条数）",
			example = "true")
	public Boolean more;

	@Schema(
			description = "**条件键（goodsScroll/goodsGrid）**：商品数组（分页切片 + 富化，查无商品数据的元素被剔除）；"
					+ "shop/store 组件的 data 为门店行数组；contentpart 的 data 为含 data 子数组的对象；"
					+ "coupon 在 config 中缺失时补 []",
			example = "[{\"goods_id\":3001,\"item_id\":4001,\"price\":9900,\"title\":\"示例商品\"}]")
	@ArraySchema(
			arraySchema = @Schema(description = "goodsScroll/goodsGrid 为商品数组；shop/store 为门店数组；contentpart 为对象（见描述）"),
			schema = @Schema(implementation = ThemeFrontPagesTemplateGoodsDatumDoc.class))
	public List<Object> data;

	@Schema(
			description = "**条件键（goodsGridTab）**：tab 集合，**对象（键为 tab 标识）或数组**，保持配置原形态；"
					+ "每 tab 追加 more 与 goodsList",
			example = "{\"0\":{\"more\":false,\"goodsList\":[]}}")
	@ArraySchema(
			arraySchema = @Schema(description = "tab 数组形态；配置为对象时键是 tab 标识、值同构"),
			schema = @Schema(ref = "#/components/schemas/ThemeFrontPagesTemplateGridTab"))
	public List<Object> list;

	@Schema(
			description = "**条件键（nearbyShop/store）**：选中标签被覆写为标签行数组"
					+ "（nearbyShop → 门店标签 10 键；store → 商品标签 13 键；原配置无有效 tag_id 时保留原值）",
			example = "[{\"tag_id\":5,\"tag_name\":\"附近好店\"}]")
	@ArraySchema(
			arraySchema = @Schema(description = "标签行数组（nearbyShop 为门店标签；store 为商品标签，形状见下）"),
			schema = @Schema(ref = "#/components/schemas/ThemeFrontPagesTemplateDistributorTag"))
	public List<Object> seletedTags;

	@Schema(
			description = "**条件键（coupon，仅 config 副本）**：卡券包数组（按 package_id 或 id 过滤掉不存在的包）",
			example = "[{\"package_id\":8}]")
	public List<Object> voucher_package;
}
