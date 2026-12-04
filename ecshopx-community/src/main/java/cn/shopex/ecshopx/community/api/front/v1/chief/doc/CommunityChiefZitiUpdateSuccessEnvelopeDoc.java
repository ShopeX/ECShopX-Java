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
 * 仅 OpenAPI 文档；修改自提点成功信封（标准 ApiResult；data=重查行恒 18 键，复用 CommunityChiefZitiRow；**更新回显 regions 空白/非法 → []（emptyAsArray=true），与列表 null 形态不同**）。
 * 副作用（事务）：isset 键 UPDATE + updated_at（0 行 → 422 未查询到更新数据）；无业务键不 UPDATE。方法级 DINGO_422。
 */
@Schema(name = "CommunityChiefZitiUpdateSuccessEnvelope")
public class CommunityChiefZitiUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "重查行（恒 18 键；regions 空白 → []）")
	public CommunityChiefZitiRowDoc data;
}
