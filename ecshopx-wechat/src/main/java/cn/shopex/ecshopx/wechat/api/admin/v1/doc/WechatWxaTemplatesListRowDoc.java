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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；模版列表（/wxa/templates/list）行（多态）。
 * DB 分支（wxapp_template 未禁用行 created 倒序 LIMIT 100 非空）：**16 键** = toTemplateRowMap 14 键（id/key_name/name/tag/template_id/template_id_2/version/is_only/description/domain/is_disabled/created/updated/desc；desc 与 description 同值重复键；domain JSON+Redis 五列合并）+ template_name + is_open=true。
 * fallback 分支（template-list-use-fallback-only=true 或 DB 空；配置 wxa-template-list-fallback-keys 逗号分隔，缺省空）：**裁剪为 9 键**（key_name/name/tag/template_id/version/desc/domain/template_name/is_open）；domain 五列各转字符串数组。
 * JWT authorizer_appid 被读取但 service 未使用（代码原样）。
 */
@Schema(name = "WechatWxaTemplatesListRow")
public class WechatWxaTemplatesListRowDoc {

	@Schema(description = "模板行自增 id（仅 DB 分支；fallback 行来源配置时为 null 且被裁剪）", example = "3")
	public Long id;

	@Schema(description = "模板 key", example = "yykweishop")
	public String key_name;

	@Schema(description = "模板显示名", example = "默认商城模板")
	public String name;

	@Schema(description = "模板标签", example = "default")
	public String tag;

	@Schema(description = "微信模板ID（DB null → 0；fallback 配置整数解析失败 → 0）", example = "12")
	public Object template_id;

	@Schema(description = "微信模板ID2（仅 DB 分支；null → 0）", example = "0")
	public Integer template_id_2;

	@Schema(description = "模板版本（DB 行值；fallback 配置值）", example = "v1.0.0")
	public String version;

	@Schema(description = "是否独占（仅 DB 分支）", example = "false")
	public Boolean is_only;

	@Schema(description = "模板描述（仅 DB 分支；与 desc 同值重复键，代码原样）", example = "默认模板")
	public String description;

	@Schema(description = "域名结构（五列 requestdomain/wsrequestdomain/uploaddomain/downloaddomain/webviewdomain；DB 分支 JSON+Redis 合并；fallback 分支各列字符串数组）", example = "{\"requestdomain\":[],\"wsrequestdomain\":[],\"uploaddomain\":[],\"downloaddomain\":[],\"webviewdomain\":[]}")
	public java.util.Map<String, Object> domain;

	@Schema(description = "是否禁用（仅 DB 分支；查询已过滤禁用恒 false）", example = "false")
	public Boolean is_disabled;

	@Schema(description = "创建时间（仅 DB 分支）", example = "2026-01-01T00:00:00")
	public Object created;

	@Schema(description = "更新时间（仅 DB 分支）", example = "2026-01-01T00:00:00")
	public Object updated;

	@Schema(description = "模板描述（与 description 同值）", example = "默认模板")
	public String desc;

	@Schema(description = "模板 key（恒追加，与 key_name 同值）", example = "yykweishop")
	public String template_name;

	@Schema(description = "是否开通（恒 true）", example = "true")
	public Boolean is_open;
}
