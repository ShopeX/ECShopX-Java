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

/**
 * 仅 OpenAPI 文档；推广文章行（WxappPromotionArticlesService.getPromotionArticles，**恒 6 键**）。
 *
 * <p>查询：company_id + template_name + page_name + **version 固定 v1.0.0**（可选 name 精确过滤），
 * 按 sort_by → id 升序；无命中 → 空数组。
 */
@Schema(name = "WechatFrontPromotionArticlesRow", description = "推广文章行（恒 6 键）")
public class WechatFrontPromotionArticlesRowDoc {

	@Schema(description = "装修配置行 ID（weapp_setting.id）", example = "7001")
	public Long id;

	@Schema(description = "小程序模板标识（与请求 template_name 一致）", example = "default")
	public String template_name;

	@Schema(description = "公司 ID", example = "38")
	public Long company_id;

	@Schema(description = "组件/配置名（可用 name 精确过滤）", example = "promotionArticles")
	public String name;

	@Schema(description = "页面标识（空白归一 index）", example = "index")
	public String page_name;

	@Schema(description = "装修配置对象（动态键；首行数组元素已裁剪 viewcontent/content）")
	public WechatFrontPromotionArticlesParamsDoc params;
}
