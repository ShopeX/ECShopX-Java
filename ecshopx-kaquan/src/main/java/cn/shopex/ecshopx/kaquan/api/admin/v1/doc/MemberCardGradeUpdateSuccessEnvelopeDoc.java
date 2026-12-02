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

/**
 * 仅 OpenAPI 文档；更新会员卡等级成功信封（标准 ApiResult，MemberCardController.updateMembercardGrade）。
 * data 固定 {status:true}。副作用（事务）：membercard_grade 全量替换（删除未保留等级 + 逐条 insert/update）；
 * 每等级同步多语言默认语言切片；事务外重建券包 grade 触发绑定并清空对应领取记录；类级 @ShopLog 写操作员日志。
 */
@Schema(name = "MemberCardGradeUpdateSuccessEnvelope")
public class MemberCardGradeUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果")
	public MemberCardGradeUpdateDataDoc data;

	@Schema(name = "MemberCardGradeUpdateData")
	public static class MemberCardGradeUpdateDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}