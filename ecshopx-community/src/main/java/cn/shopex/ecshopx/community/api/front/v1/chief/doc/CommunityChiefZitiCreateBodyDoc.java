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
 * 仅 OpenAPI 文档；添加自提点请求体（@FlexibleBody(required=false)：JSON CT query 非空白先入 + body putAll；非法 JSON 不报错）。
 * ziti_name/address 必填（空白 → **方法级 DINGO_422 → 嵌入 422** 自提点名称不能为空/地址不能为空）。
 * province/city/area/ziti_contact_user/ziti_contact_mobile/ziti_pics 可选（空白 → null）；lat/lng 可选（toString trim；空 → null）；
 * regions_id/regions 可选（字符串原样 trim 存储；集合/Map/数组 JSON 序列化；序列化失败 → 422 参数类型错误）；
 * is_default 宽松布尔（1/true → true，其他 false）；ziti_status 缺省 success（非空白原样）。
 */
@Schema(name = "CommunityChiefZitiCreateBody")
public class CommunityChiefZitiCreateBodyDoc {

	@Schema(description = "自提点名（必填非空白）", requiredMode = Schema.RequiredMode.REQUIRED, example = "小区东门自提点")
	public String ziti_name;

	@Schema(description = "地址（必填非空白）", requiredMode = Schema.RequiredMode.REQUIRED, example = "某路 1 号")
	public String address;

	@Schema(description = "省（可选；空白 → null）")
	public String province;

	@Schema(description = "市（可选）")
	public String city;

	@Schema(description = "区（可选）")
	public String area;

	@Schema(description = "区域 id（可选；字符串原样或数组 JSON 序列化）", example = "[310000]")
	public Object regions_id;

	@Schema(description = "区域（可选；同上）", example = "[\"上海市\"]")
	public Object regions;

	@Schema(description = "纬度（可选；toString trim）")
	public Object lat;

	@Schema(description = "经度（可选）")
	public Object lng;

	@Schema(description = "联系人（可选）")
	public String ziti_contact_user;

	@Schema(description = "联系手机号（可选）")
	public String ziti_contact_mobile;

	@Schema(description = "图片（可选）")
	public String ziti_pics;

	@Schema(description = "默认标记（可选；1/true → true；缺省 false）", example = "0")
	public Object is_default;

	@Schema(description = "状态（可选；缺省 success；非空白原样）", example = "success")
	public String ziti_status;
}
