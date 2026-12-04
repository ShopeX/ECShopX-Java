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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；模板详情装修组件行（buildDecoratedComponentRows，**恒 6 键**）。
 * params 为装修配置对象（PHP 序列化解码，country-code 语言译文优先）：键集随组件类型动态
 * （固定追加 user_id/distributor_id/e_activity_id；goodsScroll/goodsGrid 追加 data/more；goodsGridTab 追加 list（tab 内含 goodsList/more）；
 * contentpart/shop/store 各有富化键；商品 datum 富化 name/logo/items/price/imgUrl/merchant_status 等）；经 templateFilter/templateHandler 处理。
 */
@Schema(name = "ThemePagesTemplateDetailComponent")
public class ThemePagesTemplateDetailComponentDoc {

	@Schema(description = "装修配置行ID（weapp_setting.id）", example = "5001")
	public Long id;

	@Schema(description = "模板展示类型标识", example = "default")
	public String template_name;

	@Schema(description = "公司ID", example = "1")
	public Long company_id;

	@Schema(description = "组件名（goodsScroll/goodsGrid/goodsGridTab/contentpart/shop/store 等）", example = "goodsScroll")
	public String name;

	@Schema(description = "页面标识（空白 → index）", example = "index")
	public String page_name;

	@Schema(description = "装修配置对象（动态键：随组件类型；固定追加 user_id/distributor_id/e_activity_id；样例为 goodsScroll 形态）",
			example = "{\"name\":\"goodsScroll\",\"base\":{\"title\":\"推荐商品\"},\"user_id\":0,\"distributor_id\":0,\"e_activity_id\":0,\"more\":false,\"data\":[]}")
	public java.util.Map<String, Object> params;
}
