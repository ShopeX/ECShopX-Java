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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取指定用户付费会员等级到期时间成功信封（标准 ApiResult，VipGradeController.getAllUserVipGrade）。
 * data 固定 {is_open, list}：is_open=是否存在未禁用等级（无 → false 且 list=[]）；
 * list 为未禁用等级行（第 1 页 100 条、created 升序）附用户到期信息。只读。
 */
@Schema(name = "VipGradeUseListSuccessEnvelope")
public class VipGradeUseListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "使用列表结果")
	public VipGradeUseListDataDoc data;

	@Schema(name = "VipGradeUseListData")
	public static class VipGradeUseListDataDoc {

		@Schema(description = "是否存在未禁用等级（无 → false 且 list=[]）", example = "true")
		public Boolean is_open;

		@Schema(description = "等级使用行（无未禁用等级时空数组）")
		public List<VipGradeUseListRowDoc> list;
	}
}