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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；活动列表 ziti 元素：community_activity_ziti 5 键 + community_chief_ziti 18 键
 * putAll 覆盖合并（ziti_id 取团长自提点值）= 22 键；团长自提点查无的行被剔除。
 */
@Schema(name = "CommunityActivityZitiRow", description = "活动自提点行（22 键：活动关联 5 + 团长自提点 18 覆盖合并）")
public class CommunityActivityZitiRowDoc {

	@Schema(description = "活动自提点关联行 id", example = "1")
	public Long id;

	@Schema(description = "活动 id", example = "1")
	public Long activity_id;

	@Schema(description = "自提点 id（团长自提点值覆盖）", example = "3")
	public Long ziti_id;

	@Schema(description = "成团数量条件（活动自提点配置）", nullable = true, example = "10")
	public Integer condition_num;

	@Schema(description = "备注（活动自提点配置）", nullable = true)
	public String remark;

	@Schema(description = "团长 id", nullable = true, example = "5")
	public Long chief_id;

	@Schema(description = "自提点名称", nullable = true, example = "示例小区自提点")
	public String ziti_name;

	@Schema(description = "省", nullable = true, example = "上海市")
	public String province;

	@Schema(description = "市", nullable = true, example = "上海市")
	public String city;

	@Schema(description = "区", nullable = true, example = "黄浦区")
	public String area;

	@Schema(description = "地区编号集合（JSON 字符串原样）", nullable = true)
	public String regions_id;

	@Schema(description = "地区名称集合（JSON 字符串原样）", nullable = true)
	public String regions;

	@Schema(description = "详细地址", nullable = true, example = "示例路100号")
	public String address;

	@Schema(description = "经度（字符串）", nullable = true)
	public String lng;

	@Schema(description = "纬度（字符串）", nullable = true)
	public String lat;

	@Schema(description = "联系人", nullable = true, example = "张三")
	public String ziti_contact_user;

	@Schema(description = "联系电话", nullable = true, example = "13800138000")
	public String ziti_contact_mobile;

	@Schema(description = "自提点图片", nullable = true)
	public String ziti_pics;

	@Schema(description = "是否默认自提点", nullable = true, example = "true")
	public Boolean is_default;

	@Schema(description = "自提点状态", nullable = true)
	public String ziti_status;

	@Schema(description = "创建时间（Unix 秒，团长自提点值覆盖）", nullable = true, example = "1700000000")
	public Integer created_at;

	@Schema(description = "更新时间（Unix 秒，团长自提点值覆盖）", nullable = true, example = "1700000000")
	public Integer updated_at;
}