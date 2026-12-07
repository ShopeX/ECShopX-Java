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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；推广文章列表响应（**非 ApiResult：控制器直接返回 {"data":[...]}，无 code/msg**，
 * wechat front WxappController.getPromotionArticles）。
 *
 * <p>data 为行数组（行恒 6 键）；无命中 → **[]**。
 *
 * <p>**首行裁剪**：仅 list[0].params 为**数组**时，其每个对象元素移除 viewcontent 与 content；
 * params 为对象时不裁剪，其余行也不裁剪（详情端点另有裁剪规则）。
 *
 * <p>副作用：无（只读 SELECT + 语言分表读）。
 */
@Schema(
		name = "WechatFrontPromotionArticlesBody",
		description = "推广文章列表响应（裸 {data:[...]}，无 code/msg）")
public class WechatFrontPromotionArticlesBodyDoc {

	@Schema(description = "推广文章行数组（sort_by → id 升序；无命中 → []）")
	@ArraySchema(
			arraySchema = @Schema(description = "推广文章行"),
			schema = @Schema(implementation = WechatFrontPromotionArticlesRowDoc.class))
	public List<WechatFrontPromotionArticlesRowDoc> data;
}
