/*
 * Copyright 2023 HM Revenue & Customs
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

package views.arrival

import controllers.arrival.routes
import generators.Generators
import models.FunctionalError.FunctionalErrorWithoutSection
import models.FunctionalErrors.FunctionalErrorsWithoutSection
import org.scalacheck.Arbitrary.arbitrary
import play.twirl.api.HtmlFormat
import uk.gov.hmrc.govukfrontend.views.viewmodels.table.Table
import viewModels.arrival.UnloadingRemarkWithFunctionalErrorsViewModel
import views.behaviours.{PaginationViewBehaviours, TableViewBehaviours}
import views.html.arrival.UnloadingRemarkWithFunctionalErrorsView

class UnloadingRemarkWithFunctionalErrorsViewSpec
    extends PaginationViewBehaviours[FunctionalErrorWithoutSection, UnloadingRemarkWithFunctionalErrorsViewModel]
    with TableViewBehaviours
    with Generators {

  override val viewModel: UnloadingRemarkWithFunctionalErrorsViewModel =
    arbitraryUnloadingRemarkWithFunctionalErrorsViewModel.arbitrary.sample.value

  override val tables: Seq[Table] = Seq(viewModel.table)

  override def buildViewModel(
      totalNumberOfItems: Int,
      currentPage: Int,
      numberOfItemsPerPage: Int
  ): UnloadingRemarkWithFunctionalErrorsViewModel =
    viewModel.copy(
      functionalErrors = {
        def error: FunctionalErrorWithoutSection = arbitrary[FunctionalErrorWithoutSection].sample.value
        FunctionalErrorsWithoutSection(Seq.fill(totalNumberOfItems)(error))
      },
      currentPage = currentPage,
      numberOfItemsPerPage = numberOfItemsPerPage
    )

  override val prefix: String        = "arrival.ie057.review.unloading.message"
  override val movementsPerPage: Int = paginationAppConfig.numberOfErrorsPerPage

  override def view: HtmlFormat.Appendable = applyView(viewModel)

  override def viewWithSpecificPagination(
      viewModel: UnloadingRemarkWithFunctionalErrorsViewModel
  ): HtmlFormat.Appendable =
    applyView(viewModel)

  private def applyView(
      viewModel: UnloadingRemarkWithFunctionalErrorsViewModel
  ): HtmlFormat.Appendable =
    injector
      .instanceOf[UnloadingRemarkWithFunctionalErrorsView]
      .apply(viewModel, arrivalIdP5, messageId)(fakeRequest, messages)

  behave.like(pageWithTitle())

  behave.like(pageWithBackLink())

  behave.like(pageWithHeading())

  behave.like(pageWithPagination())

  behave.like(pageWithTables())

  behave.like(pageWithoutFormAction())

  behave.like(pageWithoutSubmitButton())

  behave.like(pageWithCaption(viewModel.caption))

  behave.like(pageWithSpecificContent("paragraph-1", viewModel.paragraph1))

  behave.like(
    pageWithLink(
      "helpdesk-link",
      viewModel.paragraph2,
      frontendAppConfig.nctsEnquiriesUrl
    )
  )

  behave.like(pageWithSubmitButton("Make unloading remarks"))

  behave.like(
    pageWithLink(
      "arrival-link",
      viewModel.hyperlink,
      routes.ViewAllArrivalsController.onPageLoad(None, None).url
    )
  )

}
