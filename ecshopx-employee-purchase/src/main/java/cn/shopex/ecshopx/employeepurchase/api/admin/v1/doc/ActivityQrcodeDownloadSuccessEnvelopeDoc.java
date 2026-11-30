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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；下载活动企业小程序码成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * ActivityController:651）。data 恒 1 键 status=true。
 * 副作用：校验可导出（无数据 → 422「导出有误,暂无数据导出」）后**异步派发**小程序码导出任务；文件不在本响应返回。
 * @Activated(routeAlias="employeepurchase.activity.download_qrcode")。
 */
@Schema(name = "ActivityQrcodeDownloadSuccessEnvelope")
public class ActivityQrcodeDownloadSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "导出受理结果（恒 1 键）")
	public ActivityQrcodeDownloadDataDoc data;

	@Schema(name = "ActivityQrcodeDownloadData")
	public static class ActivityQrcodeDownloadDataDoc {

		@Schema(description = "固定 true（任务已受理）", example = "true")
		public Boolean status;
	}
}