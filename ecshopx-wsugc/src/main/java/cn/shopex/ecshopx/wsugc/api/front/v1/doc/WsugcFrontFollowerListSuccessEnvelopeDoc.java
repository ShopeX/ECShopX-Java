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

package cn.shopex.ecshopx.wsugc.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；关注/粉丝列表成功信封（**标准 ApiResult**，wsugc front
 * FollowerController.getFollowerList → FrontUgcFollowerListService.buildList）。
 *
 * <p>data 恒 3 键 {list, pager, total_count}（键按字母序）；pager 恒 3 键 {count, page_no, page_size}。
 * **total_count = 分页总数 − 本页被跳过的行数**（对端 ID≤0 且官方配置缺失时仍会补行，正常等于分页总数）。
 *
 * <p>**user_type**：user=我关注的人；其它值（含缺省）=follower 我的粉丝。
 * **company_id 缺省/≤0 归 1**（**不取 claims 公司**）。
 * **user_id 未传 → 422「用户信息不完整」**；传空串 → 用 JWT 会员；传值 → 用该值（解析失败回落 JWT 会员）。
 * page_no 缺省 1；page_size 缺省 20（只接受 1..50）。
 *
 * <p>副作用：无（只读 SELECT + 会员微信资料 + 官方账号配置）。
 */
@Schema(
		name = "WsugcFrontFollowerListSuccessEnvelope",
		description = "关注/粉丝列表成功信封（标准 ApiResult；data={list,pager,total_count}）")
public class WsugcFrontFollowerListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页数据（恒 3 键）")
	public WsugcFrontFollowerListDataDoc data;

	@Schema(name = "WsugcFrontFollowerListData", description = "分页数据（list/pager/total_count）")
	public static class WsugcFrontFollowerListDataDoc {

		@Schema(description = "列表行（created 倒序；无命中 → []）")
		@ArraySchema(
				arraySchema = @Schema(description = "行数组"),
				schema = @Schema(implementation = WsugcFrontFollowerListRowDoc.class))
		public List<WsugcFrontFollowerListRowDoc> list;

		@Schema(description = "分页信息（恒 3 键）")
		public WsugcFrontFollowerListPagerDoc pager;

		@Schema(description = "总数（分页总数减去本页跳过行）", example = "8")
		public Long total_count;
	}

	@Schema(name = "WsugcFrontFollowerListPager", description = "分页信息（count/page_no/page_size）")
	public static class WsugcFrontFollowerListPagerDoc {

		@Schema(description = "总数（与 total_count 同值）", example = "8")
		public Long count;

		@Schema(description = "当前页码（生效值）", example = "1")
		public Integer page_no;

		@Schema(description = "每页条数（生效值，1..50）", example = "20")
		public Integer page_size;
	}
}
