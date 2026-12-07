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

package cn.shopex.ecshopx.wechat.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；推广文章的装修配置对象（**动态键容器**：weapp_setting.params 经 PHP 序列化解码，
 * 语言分表命中时整体改用译文；键集由装修配置决定）。
 *
 * <p>**商品类组件富化**（name=goodsScroll/goodsGrid 且 data 非空数组，或 name=goodsGridTab 且 list 为容器）：
 * data / list 内商品元素被写入价格、图片、标题、品牌、会员价、促销、跨境税等键，
 * 并按公司 base 设置追加 **merchant_status**（OEM 数云模式下不追加）。
 *
 * <p>**列表端点额外裁剪**：**仅第一行**的 params **数组元素**会移除 viewcontent 与 content 两键
 * （params 为对象时不裁剪；其余行保留全文）。
 */
@Schema(
		name = "WechatFrontPromotionArticlesParams",
		description = "装修配置对象（动态键；商品组件富化；首行数组元素裁剪 viewcontent/content）")
public class WechatFrontPromotionArticlesParamsDoc {

	@Schema(
			description = "商品数组（**条件键**：goodsScroll/goodsGrid；元素含服务端富化的价格/图片/标题等键）",
			example = "[{\"goods_id\":3001,\"item_id\":4001,\"price\":9900,\"title\":\"示例商品\"}]")
	public List<Object> data;

	@Schema(
			description = "tab 容器（**条件键**：goodsGridTab；对象或数组，元素内 goodsList 同样被富化）",
			example = "{\"0\":{\"goodsList\":[],\"more\":false}}")
	public Object list;

	@Schema(
			description = "文章正文（**条件键**：配置自带；**列表端点会从首行 params 的数组元素中移除**）",
			example = "<p>正文</p>")
	public String content;

	@Schema(
			description = "文章预览正文（**条件键**：同上，列表端点首行数组元素中被移除）",
			example = "<p>预览</p>")
	public String viewcontent;
}
