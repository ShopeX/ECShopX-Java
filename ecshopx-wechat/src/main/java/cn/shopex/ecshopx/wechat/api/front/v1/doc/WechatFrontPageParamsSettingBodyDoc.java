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
 * 仅 OpenAPI 文档；页面参数配置响应（**非 ApiResult：{"data": ...}，无 code/msg**，
 * wechat front WxappController.getParamByTempName → WxappPageParamsSettingService.getParamByTempName）。
 *
 * <p>**data 双模式（由 name 决定）**：
 * <ul>
 *   <li>**name 缺省/空白/字面 "0" → 聚合模式**：data = {list, config}，
 *       **page_name 含 custom_ 且解析出有效 ID 时追加 share**；
 *       config = list 中 params 同时含 name 与 base 的**浅拷贝**</li>
 *   <li>**name 为其它非空值 → 明细模式**：**data 直接是行数组**（无 list/config 包装）</li>
 * </ul>
 *
 * <p>行恒 6 键（id/template_name/company_id/name/page_name/params）。
 * page_name 缺省 index；**custom_ 后缀**支持 salesperson / my / 数字 ID，解析为 0 → {list:[],config:[]}。
 * version 缺省 v1.0.0；country_code 缺省 zh-CN。
 *
 * <p>params 处理：解码非对象 → 嵌入 422「装修配置格式无效」；商品组件富化；
 * **is_open 松散为假（false/0/"0"）时把 data 置为 []**；
 * **page_name=category 且 distributor_id&gt;0 时把首行 params.data 换成分类树**。
 *
 * <p>副作用：无（只读 SELECT + 语言分表读）。
 */
@Schema(
		name = "WechatFrontPageParamsSettingBody",
		description = "页面参数配置响应（裸 {data}；聚合模式对象 / 明细模式数组）")
public class WechatFrontPageParamsSettingBodyDoc {

	@Schema(
			description = "聚合模式 → {list,config[,share]}；明细模式 → **行数组**",
			oneOf = {WechatFrontPageParamsSettingAggregateDoc.class, WechatFrontPromotionArticlesRowDoc[].class})
	public Object data;

	@Schema(
			name = "WechatFrontPageParamsSettingAggregate",
			description = "聚合模式数据（list/config 恒在；share 为条件键）")
	public static class WechatFrontPageParamsSettingAggregateDoc {

		@Schema(description = "装修组件行（恒 6 键；无命中 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "组件行"),
				schema = @Schema(implementation = WechatFrontPromotionArticlesRowDoc.class))
		public List<WechatFrontPromotionArticlesRowDoc> list;

		@Schema(description = "params 浅拷贝数组（仅 params 同时含 name 与 base 的组件）")
		@ArraySchema(
				arraySchema = @Schema(description = "params 副本"),
				schema = @Schema(implementation = WechatFrontPromotionArticlesParamsDoc.class))
		public List<WechatFrontPromotionArticlesParamsDoc> config;

		@Schema(description = "**条件键**：自定义页信息（聚合模式 + custom_ 页面命中时才有）")
		public WechatFrontPageParamsShareDoc share;

		@Schema(description = "**形状占位，实际响应不含此键**：category 分支写入 params.data 的分类树节点", implementation = WechatFrontPageParamsCategoryNodeDoc.class)
		public WechatFrontPageParamsCategoryNodeDoc _categoryNodeShape;
	}
}
