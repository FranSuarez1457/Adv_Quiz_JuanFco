package es.ulpgc.eite.da.advquiz.question;

import android.util.Log;

import java.lang.ref.WeakReference;

import es.ulpgc.eite.da.advquiz.app.AppMediator;
import es.ulpgc.eite.da.advquiz.app.CheatToQuestionState;
import es.ulpgc.eite.da.advquiz.app.QuestionToCheatState;

public class QuestionPresenter implements QuestionContract.Presenter {

  public static String TAG = "AdvQuiz.QuestionPresenter";

  private AppMediator mediator;
  private WeakReference<QuestionContract.View> view;
  private QuestionState state;
  private QuestionContract.Model model;

  public QuestionPresenter(AppMediator mediator) {
    this.mediator = mediator;
  }

  @Override
  public void onCreatedCalled() {
    Log.e(TAG, "onCreatedCalled");

    // init the state
    state = new QuestionState();

    // TODO: include code if necessary
    state.quizIndex = model.getQuizIndex();
    state.question = model.getQuestion();
    state.option1 = model.getOption1();
    state.option2 = model.getOption2();
    state.option3 = model.getOption3();
    state.result = model.getEmptyResultText();

    state.answerCheated = false;
    state.optionClicked = false;
    state.option = 0;

    disableNextButton();
  }


  @Override
  public void onRecreatedCalled() {
    Log.e(TAG, "onRecreatedCalled");

    // TODO: include code if necessary
    state = mediator.getQuestionState();
    model.setQuizIndex(state.quizIndex);
  }


  @Override
  public void onResumeCalled() {
    Log.e(TAG, "onResumeCalled");

    // TODO: include code if necessary
    CheatToQuestionState savedState = mediator.getCheatToQuestionState();
    if (savedState != null) {
      state.answerCheated = savedState.answerCheated;
    }

    if (state.answerCheated) {
      if (!model.hasQuizFinished()) {
        onNextButtonClicked();
        return;
      } else {
        state.optionEnabled = false;
        state.option1Enabled = false;
        state.option2Enabled = false;
        state.option3Enabled = false;
        state.nextEnabled = false;
        state.cheatEnabled = true;
      }
    }

    // update the view
    view.get().displayQuestionData(state);

  }


  @Override
  public void onPauseCalled() {
    Log.e(TAG, "onPauseCalled");

    // TODO: include code if necessary
    state.quizIndex = model.getQuizIndex();
    mediator.setQuestionState(state);
  }

  @Override
  public void onDestroyCalled() {
    Log.e(TAG, "onDestroyCalled");
  }

  @Override
  public void onOptionButtonClicked(int option) {
    Log.e(TAG, "onOptionButtonClicked");

    // TODO: include code if necessary
    state.optionClicked = true;
    state.option = option;

    boolean isCorrect = model.isCorrectOption(option);
    if (isCorrect) {
      state.result = model.getCorrectResultText();
      state.cheatEnabled = false;
    } else {
      state.result = model.getIncorrectResultText();
      state.cheatEnabled = true;
    }

    state.optionEnabled = false;
    state.option1Enabled = false;
    state.option2Enabled = false;
    state.option3Enabled = false;
    state.nextEnabled = !model.hasQuizFinished();

    view.get().displayQuestionData(state);
  }

  @Override
  public void onNextButtonClicked() {
    Log.e(TAG, "onNextButtonClicked");

    // TODO: include code if necessary
    model.incrQuizIndex();
    state.quizIndex = model.getQuizIndex();
    state.question = model.getQuestion();
    state.option1 = model.getOption1();
    state.option2 = model.getOption2();
    state.option3 = model.getOption3();
    state.result = model.getEmptyResultText();

    state.answerCheated = false;
    state.optionClicked = false;
    state.option = 0;

    disableNextButton();

    if (view.get() != null) {
      view.get().displayQuestionData(state);
    }
  }

  @Override
  public void onCheatButtonClicked() {
    Log.e(TAG, "onCheatButtonClicked");

    // TODO: include code if necessary
    mediator.setQuestionToCheatState(new QuestionToCheatState(model.getCorrectAnswer()));
    view.get().navigateToCheatScreen();
  }

  private void disableNextButton() {
    state.optionEnabled = true;
    state.option1Enabled = true;
    state.option2Enabled = true;
    state.option3Enabled = true;
    state.cheatEnabled = true;
    state.nextEnabled = false;
  }

  @Override
  public void injectView(WeakReference<QuestionContract.View> view) {
    this.view = view;
  }

  @Override
  public void injectModel(QuestionContract.Model model) {
    this.model = model;
  }

}
