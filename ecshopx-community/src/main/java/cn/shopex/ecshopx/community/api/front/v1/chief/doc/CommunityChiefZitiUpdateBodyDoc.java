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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；修改自提点请求体（@FlexibleBody(required=false)：JSON CT query 非空白先入 + body putAll；非法 JSON 不报错）。
 * **14 键全部可选、键存在且非 null 才更新**（isset 语义；空串会覆盖为空串/null 视字段）；无任何业务键 → 不 UPDATE 仅重查回显。
 * 字段处理同创建（regions JSON 序列化失败 → 422 参数类型错误；is_default 宽松布尔；ziti_status 空白 → success）。
 */
@Schema(name = "CommunityChiefZitiUpdateBody")
public class CommunityChiefZitiUpdateBodyDoc {

	@Schema(description = "自提点名（可选；isset 才更新；stringVal trim）")
	public String ziti_name;

	@Schema(description = "省（可选）")
	public String province;

	@Schema(description = "市（可选）")
	public String city;

	@Schema(description = "区（可选）")
	public String area;

	@Schema(description = "区域 id（可选；字符串原样或集合 JSON）")
	public Object regions_id;

	@Schema(description = "区域（可选）")
	public Object regions;

	@Schema(description = "地址（可选）")
	public String address;

	@Schema(description = "纬度（可选）")
	public Object lat;

	@Schema(description = "经度（可选）")
	public Object lng;

	@Schema(description = "联系人（可选）")
	public String ziti_contact_user;

	@Schema(description = "联系手机号（可选）")
	public String ziti_contact_mobile;

	@Schema(description = "图片（可选）")
	public String ziti_pics;

	@Schema(description = "默认标记（可选；宽松布尔）")
	public Object is_default;

	@Schema(description = "状态（可选；空白 → success）")
	public String ziti_status;
}
