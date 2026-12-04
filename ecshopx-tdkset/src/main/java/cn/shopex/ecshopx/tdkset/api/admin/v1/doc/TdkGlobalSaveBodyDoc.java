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


package cn.shopex.ecshopx.tdkset.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；TDK 全局保存请求体（**@FlexibleBody(required=false) Map，读取 title/mate_description/mate_keywords/country_code 四键**，其余键忽略）。
 * 合并规则：JSON 请求 = 扁平参数（含 []/括号折叠）+ body（body 覆盖同名）；非 JSON 仅 body。
 * 三文本键 toString（null → 空串，不 trim、无必填校验）；mate_keywords 中文逗号转英文。country_code 缺省 zh-CN。
 * **保存语义：整键覆盖写 TdkGlobal_{company_id}={语言:{title,mate_description,mate_keywords,update_time}}——其他语言切片丢失**。
 * company_id 取 Operator JWT。**本端点无服务内菜单权限二次校验（仅 @Activated + 激活校验，与 given 保存不同）**。
 */
@Schema(name = "TdkGlobalSaveBody")
public class TdkGlobalSaveBodyDoc {

	@Schema(description = "页面标题（toString；缺省空串）", example = "商城首页")
	public String title;

	@Schema(description = "meta description（toString；缺省空串）", example = "品质商城")
	public String mate_description;

	@Schema(description = "meta keywords（toString；中文逗号转英文；缺省空串）", example = "商城,品质")
	public String mate_keywords;

	@Schema(description = "语言标签（Redis 切片键；缺省/空白 → zh-CN）", example = "zh-CN")
	public String country_code;
}
