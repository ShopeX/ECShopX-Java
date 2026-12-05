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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；page_template_detail.list 元素（PagesTemplateDecoratorContentService.buildDecoratedComponentRows 恒 6 键；
 * 自定义页分支为 wechat WxaPageParamsSettingService 行，同形）。params PHP 序列化解码 + 语言译文优先；经 memberTags 过滤/templateHandler/templateFilter。
 * 解码非 Map → ResourceException 装修配置格式无效（嵌入 422）。
 */
@Schema(name = "EmployeeStoreHomeComponent", description = "装修组件行（恒 6 键）")
public class EmployeeStoreHomeComponentDoc {

	@Schema(description = "装修配置行 id（weapp_setting.id）", example = "5001")
	public Long id;

	@Schema(description = "模板展示类型标识", example = "yykweishop")
	public String template_name;

	@Schema(description = "公司 id", example = "11")
	public Long company_id;

	@Schema(description = "组件名（goodsScroll/goodsGrid/contentpart/shop/store 等）", example = "goodsScroll")
	public String name;

	@Schema(description = "页面标识（空白 → index）", example = "index")
	public String page_name;

	@Schema(description = "装修配置（动态键；恒追加 user_id/distributor_id/e_activity_id；商品组件富化 data/more）", example = "{\"name\":\"goodsScroll\",\"base\":{\"title\":\"推荐商品\"},\"user_id\":0,\"distributor_id\":0,\"e_activity_id\":0,\"more\":false,\"data\":[]}")
	public java.util.Map<String, Object> params;
}
