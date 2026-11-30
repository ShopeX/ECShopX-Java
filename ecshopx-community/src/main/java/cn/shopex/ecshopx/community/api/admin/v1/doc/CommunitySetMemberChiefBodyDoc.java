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

/**
 * 仅 OpenAPI 文档；设置团长请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CommunityChiefController.setMemberCommunity} →
 * {@code CommunityChiefService.createChiefFromAdmin}（upsert 团长 + 重建店铺绑定 + 补建会员店铺关系）。
 * JSON 时 query 与 body 合并（body 同名键优先）；distributor_id 缺失兜底读 query。
 */
@Schema(
		name = "CommunitySetMemberChiefBody",
		description =
				"设置团长请求体（8 个被读取键；user_id 与 mobile 至少一个；资料键缺省取会员信息；"
						+ "JSON 时同名 query 与 body 等价、body 优先）")
public class CommunitySetMemberChiefBodyDoc {

	@Schema(
			description =
					"会员 id（宽松 Long 解析，非数字/空白按 0；与 mobile 至少一个，否则「user_id和mobile必须选一个」"
							+ "HTTP 200+422；mobile 命中会员时**覆盖本值**；最终为 0 报「无效的用户」）",
			example = "5")
	public Object user_id;

	@Schema(
			description =
					"会员手机号（trim 后非空时按 company+mobile 查会员，命中则以其 user_id 为准（覆盖 user_id 入参）；"
							+ "查无回落 user_id；两者均无效报「无效的用户」/「无效的会员」）",
			example = "13800138000")
	public String mobile;

	@Schema(description = "团长名称（可选；trim 后非空生效，缺省取会员 username）", example = "张三")
	public String chief_name;

	@Schema(description = "团长头像 URL（可选；trim 后非空生效，缺省取会员 avatar）")
	public String chief_avatar;

	@Schema(description = "团长手机号（可选；trim 后非空生效，缺省取会员 mobile；展示/联系用，与定位会员的 mobile 独立）", example = "13800138000")
	public String chief_mobile;

	@Schema(description = "团长简介（可选；trim 后非空生效，缺省取会员资料 chief_desc）")
	public String chief_desc;

	@Schema(description = "团长详细介绍（可选；trim 后非空生效，缺省取会员资料 chief_intro）")
	public String chief_intro;

	@Schema(
			description =
					"店铺 id（**仅 distributor JWT 读取且必须 >0**（宽松解析后 ≤0 报「参数错误」HTTP 200+422）；"
							+ "非 distributor JWT 忽略入参恒 0 平台团长；决定绑定店铺与会员店铺关系）",
			example = "12")
	public Object distributor_id;
}