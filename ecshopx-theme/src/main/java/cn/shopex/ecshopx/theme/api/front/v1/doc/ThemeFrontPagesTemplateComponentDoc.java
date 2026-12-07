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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；模板详情装修组件行（buildDecoratedComponentRows，**恒 6 键**）。
 *
 * <p>组件按 weapp_setting 的 sort_by → id 升序；查询恒限定 page_name=index、
 * template_name=请求值、version（缺省 v1.0.2）、pages_template_id=解析出的模板。
 * params 解码失败（非对象）→ 嵌入 422「装修配置格式无效」。
 */
@Schema(name = "ThemeFrontPagesTemplateComponent", description = "装修组件行（恒 6 键）")
public class ThemeFrontPagesTemplateComponentDoc {

	@Schema(description = "装修配置行 ID（weapp_setting.id）", example = "5001")
	public Long id;

	@Schema(description = "模板展示类型标识（与请求 template_name 一致）", example = "default")
	public String template_name;

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(description = "组件名（goodsScroll/goodsGrid/goodsGridTab/contentpart/shop/store/nearbyShop/coupon 等）", example = "goodsScroll")
	public String name;

	@Schema(description = "页面标识（**本端点恒 index**：查询限定 page_name=index，空白归一 index）", example = "index")
	public String page_name;

	@Schema(description = "装修配置对象（动态键 + 服务端追加键，见 ThemeFrontPagesTemplateParams）")
	public ThemeFrontPagesTemplateParamsDoc params;
}
