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
 * 仅 OpenAPI 文档；小程序模板详情 data（模板行 14 键 + authorizer 恒有）。
 * 模板行：id/key_name/name/tag/template_id(null→0)/template_id_2(null→0)/version/is_only(Boolean)/description/domain(JSON+Redis 五列合并)/is_disabled/created/updated/desc（=description 重复键）。
 * authorizer：命中本公司绑定 → 16 键子对象；无 weapp 行 → {}；weapp 行 appid 空/授权行缺失 → 422「授权数据不一致」。
 */
@Schema(name = "WechatWxaTemplateDetailData")
public class WechatWxaTemplateDetailDataDoc {

	@Schema(description = "模板行ID", example = "3")
	public Long id;

	@Schema(description = "模板 key", example = "yykweishop")
	public String key_name;

	@Schema(description = "模板名称", example = "标准商城模板")
	public String name;

	@Schema(description = "标签", example = "default")
	public String tag;

	@Schema(description = "微信模板ID（null→0）", example = "12")
	public Integer template_id;

	@Schema(description = "备用模板ID（null→0）", example = "0")
	public Integer template_id_2;

	@Schema(description = "版本", example = "1.0.0")
	public String version;

	@Schema(description = "是否独占（Boolean）", example = "false")
	public Boolean is_only;

	@Schema(description = "描述", example = "标准商城")
	public String description;

	@Schema(description = "域名结构（JSON + Redis 五列合并）", example = "{\"requestdomain\":[\"https://api.example.com\"]}")
	public java.util.Map<String, Object> domain;

	@Schema(description = "是否禁用（Boolean；查询已过滤 false）", example = "false")
	public Boolean is_disabled;

	@Schema(description = "创建时间", example = "1764892800")
	public Integer created;

	@Schema(description = "更新时间（可 null）", example = "1764892800")
	public Integer updated;

	@Schema(description = "描述（**与 description 同值重复键**，代码原样）", example = "标准商城")
	public String desc;

	@Schema(description = "授权信息（16 键子对象或 {}）", example = "{}")
	public Object authorizer;
}
