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
 * 仅 OpenAPI 文档；推广文章详情响应（**非 ApiResult：控制器直接返回 {"data": ...}，无 code/msg**，
 * wechat front WxappController.getPromotionArticlesInfo
 * → WxappPromotionArticlesService.getPromotionArticlesInfo）。
 *
 * <p>**data 三形态**：
 * <ul>
 *   <li>**空数组 []** —— 列表本身无命中</li>
 *   <li>**null** —— 有列表但取不到目标块（index 缺失/非整数/越界；params 既非数组也非对象；
 *       对象形态下 index 键不存在；目标元素不是对象）</li>
 *   <li>**对象** —— 目标块的浅拷贝，**仅移除 viewcontent（保留 content）**，
 *       与列表端点「首行同时移除 viewcontent 与 content」不同</li>
 * </ul>
 *
 * <p>**index 语义按首行 params 形态分流**：数组 → 整数下标（0 起，越界 → null）；
 * 对象 → 先按原始字符串键取，再按 String.valueOf，最后尝试整数键。
 *
 * <p>副作用：无（只读 SELECT + 语言分表读）。
 */
@Schema(
		name = "WechatFrontPromotionArticlesInfoBody",
		description = "推广文章详情响应（裸 {data}；data 为对象 / null / 空数组）")
public class WechatFrontPromotionArticlesInfoBodyDoc {

	@Schema(
			description = "文章块（对象：**移除 viewcontent、保留 content**；取不到 → null；列表为空 → []）",
			oneOf = {WechatFrontPromotionArticlesParamsDoc.class, List.class},
			nullable = true)
	public Object data;
}
