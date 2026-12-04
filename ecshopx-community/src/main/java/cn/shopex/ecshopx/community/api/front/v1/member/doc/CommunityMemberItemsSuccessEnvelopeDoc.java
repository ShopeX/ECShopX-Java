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


package cn.shopex.ecshopx.community.api.front.v1.member.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；会员端团长商品列表成功信封（标准 ApiResult）。
 * 与团长端共用 getItemsList：data={total_count,list}，行 90 键（**schema 复用 admin 端 CommunityItemsListSuccessEnvelope 的行**，此处 data 结构同构自建）。
 * 差异：chief_id 必填（query）；店铺集合=该团长**全部**绑定店铺 IN（团长端仅首个）；distributor_id>0 覆盖为单店。固定 onsale+approved。只读。
 */
@Schema(name = "CommunityMemberItemsSuccessEnvelope")
public class CommunityMemberItemsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 2 键）")
	public CommunityMemberItemsDataDoc data;
}
